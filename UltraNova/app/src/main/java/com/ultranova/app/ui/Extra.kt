package com.ultranova.app.ui

import android.provider.OpenableColumns
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ultranova.app.AppVM
import com.ultranova.app.data.Supa
import com.ultranova.app.data.Video
import com.ultranova.app.data.toVideo
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun Extras(vm: AppVM) {
    if (vm.pending.isNotEmpty()) Editor(vm)
    vm.author?.let { Author(vm, it) }
    if (vm.chatsOpen) Chats(vm)
    ModuleHost(vm)
    LaunchedEffect(vm.me?.id) { if (vm.me != null) vm.checkUsername(false) }
    vm.namePrompt?.let { current ->
        var value by remember(current) { mutableStateOf(current) }
        AlertDialog(
            onDismissRequest = { if (!vm.mustName) vm.namePrompt = null },
            title = { Text("Имя пользователя") },
            text = { Column {
                OutlinedTextField(value, { value = it.take(24) }, singleLine = true)
                Text(vm.nameError.ifEmpty { "Латинские буквы, цифры, _ и точка" })
            } },
            confirmButton = { Button(onClick = { vm.saveUsername(value) }) { Text("Сохранить") } }
        )
    }
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("extras", 0) }
    LaunchedEffect(vm.me?.id) {
        val me = vm.me?.id ?: return@LaunchedEffect
        while (true) {
            try {
                val a = Supa.select("messages", "select=id&order=id.desc&limit=1&recipient=eq.$me")
                if (a.length() > 0) {
                    val id = a.getJSONObject(0).getLong("id")
                    if (id > prefs.getLong("msg_$me", 0)) {
                        android.widget.Toast.makeText(ctx, "💬 Новое сообщение: откройте «Чаты»", android.widget.Toast.LENGTH_LONG).show()
                        prefs.edit().putLong("msg_$me", id).apply()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { }
            kotlinx.coroutines.delay(10000)
        }
    }
    fun set(k: String) = prefs.getStringSet(k, emptySet())!!.toSet()
    fun flip(k: String, v: String) = prefs.edit().putStringSet(k, if (v in set(k)) set(k) - v else set(k) + v).apply()
    LaunchedEffect(vm.videos.size) { val hidden = set("hidden"); vm.videos.removeAll { it.userId in hidden } }
    if (vm.sheet == null) Row(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 48.dp), Arrangement.Center) {
        listOf("Подписки", "Для вас", "Сохранённое").forEachIndexed { i, t ->
            TextButton(onClick = { vm.showTab(i, set("saved")) }) {
                Text(t, color = Color.White.copy(alpha = if (vm.feedTab == i) 1f else .55f))
            }
        }
    }
    val scope = rememberCoroutineScope()
    vm.menuVideo?.let { v ->
        fun close() { vm.menuVideo = null }
        AlertDialog(
            onDismissRequest = { close() },
            text = {
                Column {
                    TextButton(onClick = {
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, "https://ultranova.nova-nv.top/link/" + v.id.replace("-", ""))
                        ctx.startActivity(Intent.createChooser(send, "Поделиться")); close()
                    }) { Text("Поделиться") }
                    TextButton(onClick = { flip("saved", v.id); close() }) { Text(if (v.id in set("saved")) "Убрать из сохранённого" else "Сохранить") }
                    TextButton(onClick = {
                        val me = vm.me?.id
                        if (me == null) vm.showAuth(true) else scope.launch {
                            val ok = try {
                                Supa.insert("video_reports", JSONObject().put("video_id", v.id).put("user_id", me).put("reason", "Жалоба из приложения")); true
                            } catch (e: Exception) { false }
                            android.widget.Toast.makeText(ctx, if (ok) "Жалоба отправлена" else "Не получилось отправить", android.widget.Toast.LENGTH_SHORT).show()
                            close()
                        }
                    }) { Text("Пожаловаться") }
                    TextButton(onClick = { flip("hidden", v.userId); vm.videos.removeAll { it.userId == v.userId }; vm.feedVersion++; close() }) { Text("Скрыть автора") }
                }
            },
            confirmButton = { TextButton(onClick = { close() }) { Text("Закрыть") } }
        )
    }
}

@Composable
private fun Editor(vm: AppVM) {
    val ctx = LocalContext.current
    var desc by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var music by remember { mutableStateOf<Uri?>(null) }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("Звук: оригинальный") }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
        if (u != null) {
            var size = 0L
            ctx.contentResolver.query(u, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { if (it.moveToFirst()) size = it.getLong(0) }
            if (size in 1..1_048_576) { music = u; note = "Звук: ваш MP3" } else note = "MP3 должен быть не больше 1 МБ"
        }
    }
    AlertDialog(
        onDismissRequest = { vm.pending = emptyList() },
        title = { Text("Новая публикация") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(desc, { desc = it.take(300) }, label = { Text("Описание") })
                OutlinedTextField(tags, { tags = it.take(150) }, label = { Text("Хэштеги: рыба отдых") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(from, { from = it.filter(Char::isDigit).take(3) }, Modifier.weight(1f), label = { Text("Начало, сек") })
                    OutlinedTextField(to, { to = it.filter(Char::isDigit).take(3) }, Modifier.weight(1f), label = { Text("Конец, сек") })
                }
                OutlinedButton(onClick = { pick.launch("audio/mpeg") }) { Text("Выбрать MP3") }
                Text(note + " (только для видео)")
            }
        },
        confirmButton = { Button(onClick = {
            com.ultranova.app.media.Compress.trimStartMs = (from.toLongOrNull() ?: 0L) * 1000
            com.ultranova.app.media.Compress.trimEndMs = (to.toLongOrNull() ?: 0L) * 1000
            vm.publish(desc, tags, music)
        }) { Text("Опубликовать") } },
        dismissButton = { TextButton(onClick = { vm.pending = emptyList() }) { Text("Отмена") } }
    )
}

private fun JSONArray.ids() = List(length()) { getString(it) }

@Composable
private fun Author(vm: AppVM, id: String) {
    val scope = rememberCoroutineScope()
    var name by remember(id) { mutableStateOf("…") }
    var username by remember(id) { mutableStateOf("") }
    var avatar by remember(id) { mutableStateOf("") }
    val ctx = LocalContext.current
    var followers by remember(id) { mutableStateOf(listOf<String>()) }
    var videos by remember(id) { mutableStateOf(listOf<Video>()) }
    var busy by remember(id) { mutableStateOf(true) }
    val me = vm.me?.id

    suspend fun load(who: String) = Supa.select("profiles", "select=name,username,avatar,followers,following&id=eq.$who").getJSONObject(0)

    LaunchedEffect(id) {
        try {
            val p = load(id)
            name = p.optString("name")
            username = p.optString("username")
            avatar = p.optString("avatar")
            followers = p.optJSONArray("followers")?.ids() ?: emptyList()
            val a = Supa.select("videos", "select=*&user_id=eq.$id&mod_status=neq.rejected&order=created_at.desc&limit=30")
            videos = List(a.length()) { a.getJSONObject(it).toVideo() }
            busy = false
        } catch (e: Exception) { name = "Не удалось загрузить" }
    }

    AlertDialog(
        onDismissRequest = { vm.author = null },
        title = { Text("@$name") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AvatarCircle(avatar, name, 72) {}
                if (username.isNotEmpty()) TextButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, "https://ultranova.nova-nv.top/account/@" + Uri.encode(username))
                    ctx.startActivity(Intent.createChooser(send, "Поделиться"))
                }) { Text("@$username · Поделиться") }
                Text("Подписчиков: ${followers.size}   Публикаций: ${videos.size}")
                if (me != null && me != id) Button(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        try {
                            val now = load(id).optJSONArray("followers")?.ids() ?: emptyList()
                            val add = me !in now
                            val next = if (add) now + me else now - me
                            Supa.update("profiles", "id=eq.$id", JSONObject().put("followers", JSONArray(next)))
                            val mine = load(me).optJSONArray("following")?.ids() ?: emptyList()
                            Supa.update("profiles", "id=eq.$me", JSONObject().put("following", JSONArray(if (add) (mine + id).distinct() else mine - id)))
                            followers = next
                        } catch (e: Exception) { }
                        busy = false
                    }
                }) { Text(if (me in followers) "Вы подписаны" else "Подписаться") }
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    items(videos) { v ->
                        Text(v.caption.ifBlank { "Видео · ❤️ ${v.likes}" }, Modifier.fillMaxWidth().clickable { vm.author = null; vm.goToVideo(v.id) }.padding(vertical = 10.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { vm.author = null }) { Text("Закрыть") } }
    )
}

@Composable
private fun AvatarCircle(url: String, name: String, size: Int, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        Modifier.size(size.dp).clip(CircleShape).background(Color(0xFF4F378B)).clickable(onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(name.take(1).uppercase(), color = Color.White)
        if (url.startsWith("https:") || url.startsWith("data:image"))
            coil.compose.AsyncImage(model = url, contentDescription = "Аккаунт", contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun AuthorAvatar(vm: AppVM, userId: String) {
    var name by remember(userId) { mutableStateOf("") }
    var url by remember(userId) { mutableStateOf("") }
    LaunchedEffect(userId) {
        try {
            val p = Supa.select("profiles", "select=name,avatar&id=eq.$userId").getJSONObject(0)
            name = p.optString("name"); url = p.optString("avatar")
        } catch (e: Exception) { }
    }
    AvatarCircle(url, name, 48) { vm.author = userId }
    if (userId == "YOUR_ADMIN_ID") {
        Text("✔ Создатель", color = Color(0xFF7CC4FF))
        val ctx = LocalContext.current
        if (vm.me?.id == userId) TextButton(onClick = {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ultranova.nova-nv.top/admin")))
        }) { Text("👑 Админ-панель") }
    }
}

@Composable
private fun Chats(vm: AppVM) {
    val me = vm.me?.id ?: return
    val scope = rememberCoroutineScope()
    var peer by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("Чаты") }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf(listOf<JSONObject>()) }
    fun JSONArray.objects() = List(length()) { getJSONObject(it) }

    LaunchedEffect(peer) {
        rows = emptyList()
        while (true) {
            try {
                val p = peer
                rows = if (p == null) JSONArray(Supa.rpc("my_chats", JSONObject())).objects()
                else Supa.select("messages", "select=id,sender,body&order=id.desc&limit=100&or=(and(sender.eq.$me,recipient.eq.$p),and(sender.eq.$p,recipient.eq.$me))").objects()
                error = ""
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { error = "Нет связи" }
            kotlinx.coroutines.delay(3000)
        }
    }

    AlertDialog(
        onDismissRequest = { vm.chatsOpen = false },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyColumn(Modifier.heightIn(max = 320.dp).fillMaxWidth(), reverseLayout = peer != null) {
                    items(rows) { m ->
                        if (peer == null) TextButton(onClick = { title = "@" + m.getString("username"); peer = m.getString("id") }) {
                            Text("@" + m.getString("username") + " — " + m.getString("body"), maxLines = 1)
                        } else Text((if (m.getString("sender") == me) "Вы: " else "") + m.getString("body"), Modifier.padding(vertical = 4.dp))
                    }
                }
                OutlinedTextField(input, { input = it.take(1000) }, Modifier.fillMaxWidth(), label = { Text(if (peer == null) "Имя пользователя" else "Сообщение") })
                if (error.isNotEmpty()) Text(error)
                Text("Переписка не защищена сквозным шифрованием.", style = MaterialTheme.typography.bodySmall)
                peer?.let { p ->
                    fun act(done: String, run: suspend () -> Unit) { scope.launch {
                        error = try { run(); done } catch (e: Exception) { "Не получилось" }
                    } }
                    Row {
                        TextButton(onClick = { act("Жалоба отправлена") {
                            Supa.insert("message_reports", JSONObject().put("target", p).put("reason", input.trim().ifEmpty { "Жалоба из чата" }.take(300)))
                        } }) { Text("Жалоба") }
                        TextButton(onClick = { act("Заблокирован") { Supa.insert("user_blocks", JSONObject().put("blocked", p)) } }) { Text("Блок") }
                        TextButton(onClick = { act("Разблокирован") { Supa.delete("user_blocks", "blocked=eq.$p") } }) { Text("Разблок") }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val text = input.trim()
                if (text.isNotEmpty()) scope.launch {
                    try {
                        val p = peer
                        if (p == null) {
                            val found = JSONArray(Supa.rpc("account_by_handle", JSONObject().put("h", text.removePrefix("@"))))
                            if (found.length() == 0 || found.getJSONObject(0).getString("id") == me) error = "Пользователь не найден"
                            else { title = "@" + found.getJSONObject(0).getString("handle"); input = ""; peer = found.getJSONObject(0).getString("id") }
                        } else {
                            Supa.insert("messages", JSONObject().put("recipient", p).put("body", text))
                            input = ""
                            rows = listOf(JSONObject().put("sender", me).put("body", text)) + rows
                        }
                    } catch (e: Exception) { error = "Не отправлено. Проверьте подтверждение почты." }
                }
            }) { Text(if (peer == null) "Открыть" else "Отправить") }
        },
        dismissButton = {
            TextButton(onClick = { if (peer == null) vm.chatsOpen = false else { peer = null; title = "Чаты"; input = "" } }) { Text("Назад") }
        }
    )
}

@Composable
private fun ModuleHost(vm: AppVM) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val message = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try { com.ultranova.app.Modules.install(ctx.applicationContext, uri) }
                catch (e: Throwable) { "Не удалось: " + e.javaClass.simpleName + ": " + (e.cause?.message ?: e.message ?: "").take(200) }
            }
            android.widget.Toast.makeText(ctx, message, android.widget.Toast.LENGTH_LONG).show()
        }
    }
    LaunchedEffect(vm.pickUpdate) { if (vm.pickUpdate) { vm.pickUpdate = false; pick.launch("*/*") } }
    if (vm.moduleOpen) androidx.compose.ui.window.Dialog(onDismissRequest = { vm.moduleOpen = false }) {
        androidx.compose.ui.viewinterop.AndroidView(factory = { com.ultranova.app.Modules.view(it) })
    }
}
