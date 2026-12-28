package com.ultranova.app

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.imageLoader
import com.ultranova.app.data.AVATARS
import com.ultranova.app.data.ApiException
import com.ultranova.app.data.Comment
import com.ultranova.app.data.GIFTS
import com.ultranova.app.data.Gift
import com.ultranova.app.data.I18n
import com.ultranova.app.data.Me
import com.ultranova.app.data.Store
import com.ultranova.app.data.Supa
import com.ultranova.app.data.Video
import com.ultranova.app.data.int
import com.ultranova.app.data.str
import com.ultranova.app.data.toComment
import com.ultranova.app.data.toVideos
import com.ultranova.app.media.Compress
import com.ultranova.app.media.CompressException
import com.ultranova.app.ui.Design
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.time.LocalDate
import kotlin.math.max

enum class Sheet { Comments, Search, Account }
enum class ListKind { Mine, Liked }

class InputSpec(val title: String, val placeholder: String, val password: Boolean, val initial: String, val onDone: (String) -> Unit)
class ConfirmSpec(val text: String, val onYes: () -> Unit)
data class UploadUi(
    val active: Boolean = false, val text: String = "", val sub: String = "",
    val progress: Float = 0f, val done: Boolean = false, val error: Boolean = false
)

class AppVM(app: Application) : AndroidViewModel(app) {
    private val ctx: Context get() = getApplication<Application>().applicationContext

    // ---------- preferences ----------
    var lang by mutableStateOf("ru")
    var design by mutableStateOf(Design.Glass)
    var dark by mutableStateOf(true)

    // ---------- feed ----------
    val videos = mutableStateListOf<Video>()
    var feedVersion by mutableIntStateOf(0)
    var menuVideo by mutableStateOf<Video?>(null)
    var feedTab by mutableIntStateOf(1)
    private var allVideos = listOf<Video>()

    fun showTab(tab: Int, saved: Set<String>) {
        val m = me
        if (tab == 0 && m == null) { showAuth(true); return }
        viewModelScope.launch {
            try {
                var ids = emptyList<String>()
                if (tab == 0) {
                    val f = Supa.select("profiles", "select=following&id=eq.${m!!.id}").getJSONObject(0).optJSONArray("following")
                    if (f != null) ids = List(f.length()) { f.getString(it) }
                }
                if (feedTab == 1) allVideos = videos.toList()
                val list = when (tab) {
                    0 -> allVideos.filter { it.userId in ids }
                    2 -> allVideos.filter { it.id in saved }
                    else -> allVideos
                }
                if (list.isEmpty()) { toast("Здесь пока пусто"); return@launch }
                videos.clear(); videos.addAll(list); feedTab = tab; feedVersion++
            } catch (e: Exception) { toast(friendly(e)) }
        }
    }
    var loading by mutableStateOf(true)
    var fatal by mutableStateOf<String?>(null)
    var currentVideoId by mutableStateOf<String?>(null)
    var scrollRequest by mutableStateOf<String?>(null)
    private val viewed = HashSet<String>()

    // ---------- user ----------
    var me by mutableStateOf<Me?>(null)
    var liked by mutableStateOf(setOf<String>())
    var statVideos by mutableIntStateOf(0)
    var statLikes by mutableIntStateOf(0)

    // ---------- ui state ----------
    var toastMsg by mutableStateOf("")
    var toastTick by mutableIntStateOf(0)
    var sheet by mutableStateOf<Sheet?>(null)
    var menuOpen by mutableStateOf(false)
    var langOpen by mutableStateOf(false)
    var avatarOpen by mutableStateOf(false)
    var giftOpen by mutableStateOf(false)
    var listKind by mutableStateOf<ListKind?>(null)
    var input by mutableStateOf<InputSpec?>(null)
    var confirm by mutableStateOf<ConfirmSpec?>(null)

    var comments by mutableStateOf(listOf<Comment>())
    var commentsFor by mutableStateOf<String?>(null)
    var commentsLoading by mutableStateOf(false)
    var searchResults by mutableStateOf(listOf<Video>())
    var searching by mutableStateOf(false)
    var listVideos by mutableStateOf(listOf<Video>())

    // ---------- auth ----------
    var authShow by mutableStateOf(false)
    var authLogin by mutableStateOf(true)
    var authError by mutableStateOf("")
    var authBusy by mutableStateOf(false)
    var authCooldown by mutableIntStateOf(0)

    // ---------- e-mail verification ----------
    var verifyShow by mutableStateOf(false)
    var verifySub by mutableStateOf("")
    var verifyErr by mutableStateOf("")
    var verifyCooldown by mutableIntStateOf(0)
    var verifyBusy by mutableStateOf(false)
    private var verifyAsked = false
    private var cooldownJob: Job? = null

    // ---------- upload ----------
    var up by mutableStateOf(UploadUi())
    var pickTick by mutableIntStateOf(0)

    // ---------- effects ----------
    var fxEmoji by mutableStateOf("🎁")
    var fxTick by mutableIntStateOf(0)

    fun tr(key: String): String = I18n.t(lang, key)
    fun trf(key: String, vararg kv: Pair<String, String>): String {
        var s = tr(key)
        kv.forEach { (k, v) -> s = s.replace("{$k}", v) }
        return s
    }

    fun toast(msg: String) {
        toastMsg = msg
        toastTick++
    }

    init {
        Store.init(ctx)
        I18n.load(ctx)
        lang = Store.str("lang", "ru")
        design = if (Store.str("design") == "material") Design.Material else Design.Glass
        dark = Store.bool("dark", true)
        Supa.restore()
        viewModelScope.launch {
            if (Supa.loggedIn) {
                if (Supa.refresh() || Supa.accessToken != null) {
                    try { loadMe() } catch (e: Exception) { /* offline: keep going */ }
                }
            }
            loadVideos()
        }
    }

    fun friendly(e: Throwable): String {
        val m = e.message ?: ""
        val ic = RegexOption.IGNORE_CASE
        return when {
            Regex("invalid login credentials", ic).containsMatchIn(m) -> tr("err_credentials")
            Regex("already (registered|exists)|already been registered", ic).containsMatchIn(m) -> tr("err_exists")
            Regex("row-level|policy|permission denied|email not confirmed", ic).containsMatchIn(m) -> tr("err_verify")
            Regex("exceed|too large|maximum allowed|payload", ic).containsMatchIn(m) -> tr("err_size")
            Regex("rate limit|too many", ic).containsMatchIn(m) -> tr("rate_limit").replace("{seconds}", "60")
            m == "too_big_out" -> tr("too_big_out")
            m == "too_big_in" -> tr("too_big_in")
            m.isEmpty() -> tr("err_generic")
            else -> m
        }
    }

    // ================= settings =================
    fun chooseLang(code: String) { lang = code; Store.put("lang", code); langOpen = false }
    fun toggleDesign() {
        design = if (design == Design.Glass) Design.Material else Design.Glass
        Store.put("design", if (design == Design.Material) "material" else "glass")
        toast(tr(if (design == Design.Material) "design_material" else "design_glass"))
    }
    fun toggleTheme() {
        dark = !dark
        Store.put("dark", dark)
        toast(tr("theme_changed"))
    }

    // ================= feed =================
    fun loadVideos() {
        viewModelScope.launch {
            loading = true; fatal = null
            try {
                val arr = Supa.select("videos", "select=*&mod_status=neq.rejected&order=created_at.desc&limit=50")
                val list = arr.toVideos()
                videos.clear(); videos.addAll(list)
                feedVersion++
                loadLikes()
            } catch (e: Exception) {
                fatal = friendly(e)
            } finally {
                loading = false
            }
        }
    }

    private suspend fun loadLikes() {
        val m = me ?: run { liked = emptySet(); return }
        try {
            val a = Supa.select("likes", "select=video_id&user_id=eq.${m.id}&limit=1000")
            liked = (0 until a.length()).map { a.getJSONObject(it).str("video_id") }.toSet()
        } catch (e: Exception) { /* ignore */ }
    }

    fun onViewed(v: Video) {
        currentVideoId = v.id
        if (viewed.add(v.id)) {
            viewModelScope.launch {
                try { Supa.rpc("increment_views", JSONObject().put("video_id", v.id)) } catch (e: Exception) { }
            }
        }
    }

    fun shuffle() {
        if (videos.size < 2) return
        val l = videos.shuffled()
        videos.clear(); videos.addAll(l)
        feedVersion++
        toast(tr("toast_shuffled"))
    }

    fun goToVideo(id: String) {
        closeAll()
        if (videos.any { it.id == id }) scrollRequest = id else toast(tr("not_in_feed"))
    }

    fun toggleLike(v: Video) {
        val m = me ?: run { showAuth(true); return }
        val was = liked.contains(v.id)
        setLike(v.id, !was)
        viewModelScope.launch {
            try {
                if (was) Supa.delete("likes", "video_id=eq.${v.id}&user_id=eq.${m.id}")
                else Supa.insert("likes", JSONObject().put("video_id", v.id).put("user_id", m.id))
                refreshStats()
            } catch (e: Exception) {
                setLike(v.id, was); toast(friendly(e))
            }
        }
    }

    private fun setLike(id: String, on: Boolean) {
        liked = if (on) liked + id else liked - id
        val i = videos.indexOfFirst { it.id == id }
        if (i >= 0) {
            val v = videos[i]
            videos[i] = v.copy(likes = max(0, v.likes + if (on) 1 else -1))
        }
    }

    // ================= auth =================
    fun showAuth(login: Boolean) {
        authLogin = login; authError = ""; authShow = true
    }

    fun googleSignIn(ctx: android.content.Context) {
        val state = java.util.UUID.randomUUID().toString()
        ctx.getSharedPreferences("google", 0).edit().putString("state", state).apply()
        ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://ultranova.nova-nv.top/auth/google?app=1&state=$state")))
    }

    fun finishGoogle(ctx: android.content.Context, uri: android.net.Uri) {
        val prefs = ctx.getSharedPreferences("google", 0)
        val state = prefs.getString("state", null)
        if (state == null || uri.getQueryParameter("state") != state) return // only a sign-in we started
        prefs.edit().clear().apply()
        val a = uri.getQueryParameter("a") ?: return
        val r = uri.getQueryParameter("r") ?: return
        viewModelScope.launch {
            try {
                Supa.acceptTokens(a, r)
                loadMe()
                authShow = false
                toast(tr("toast_welcome"))
                loadVideos()
            } catch (x: Exception) { toast(friendly(x)) }
        }
    }

    var namePrompt by mutableStateOf<String?>(null) // null = closed
    var mustName by mutableStateOf(false)
    var nameError by mutableStateOf("")

    fun checkUsername(fromMenu: Boolean) {
        val id = me?.id ?: run { if (fromMenu) showAuth(true); return }
        viewModelScope.launch {
            try {
                val p = Supa.select("profiles", "select=username,username_chosen&id=eq.$id").getJSONObject(0)
                val chosen = p.optBoolean("username_chosen")
                if (fromMenu || !chosen) { mustName = !chosen; nameError = ""; namePrompt = if (chosen) p.optString("username") else "" }
            } catch (e: Exception) { if (fromMenu) toast(friendly(e)) }
        }
    }

    fun saveUsername(value: String) {
        viewModelScope.launch {
            try {
                val r = Supa.rpc("set_username", JSONObject().put("u", value))
                when {
                    r.contains("ok") -> { namePrompt = null; loadMe(); loadVideos() }
                    r.contains("taken") -> nameError = "Это имя занято"
                    else -> nameError = "Латинские буквы, цифры, _ и точка, от 3 до 24"
                }
            } catch (e: Exception) { nameError = friendly(e) }
        }
    }

    var chatsOpen by mutableStateOf(false)

    var pickUpdate by mutableStateOf(false)
    var moduleOpen by mutableStateOf(false)

    fun submitAuth(email: String, password: String, name: String) {
        val e = email.trim()
        if (e.isEmpty() || password.isEmpty()) { authError = tr("fill_all"); return }
        if (!authLogin && password.length < 6) { authError = tr("weak_password"); return }
        authBusy = true; authError = ""
        viewModelScope.launch {
            try {
                if (authLogin) {
                    Supa.signIn(e, password)
                } else {
                    val has = Supa.signUp(e, password, name.trim().ifEmpty { e.substringBefore('@') })
                    if (!has) {
                        authLogin = true
                        authError = "Мы отправили письмо на $e. Нажмите ссылку в нём и войдите."
                        authBusy = false
                        return@launch
                    }
                }
                loadMe()
                authShow = false
                toast(tr(if (authLogin) "toast_welcome" else "toast_account_created"))
                loadVideos()
            } catch (x: Exception) {
                authError = friendly(x)
                if (x is ApiException && x.code == 429) startAuthCooldown(60)
            } finally {
                authBusy = false
            }
        }
    }

    private fun startAuthCooldown(sec: Int) {
        authCooldown = sec
        viewModelScope.launch {
            while (authCooldown > 0) { delay(1000); authCooldown-- }
        }
    }

    fun signOut() {
        Supa.clear()
        me = null; liked = emptySet(); verifyAsked = false; statVideos = 0; statLikes = 0
        closeAll()
        toast(tr("toast_logout"))
    }

    suspend fun loadMe() {
        val uid = Supa.userId ?: return
        val arr = Supa.select("profiles", "select=*&id=eq.$uid&limit=1")
        val p: JSONObject? = if (arr.length() > 0) arr.getJSONObject(0) else null
        val email = Supa.email
        me = Me(
            id = uid, email = email,
            name = p?.str("name")?.ifEmpty { null } ?: email.substringBefore('@'),
            avatar = p?.str("avatar")?.ifEmpty { null },
            coins = p?.int("coins") ?: 0,
            verified = p?.optBoolean("email_verified", false) ?: false
        )
        loadLikes()
        refreshStats()
        if (me?.verified == false && !verifyAsked) {
            verifyAsked = true
            openVerify()
        }
    }

    fun refreshStats() {
        val m = me ?: return
        viewModelScope.launch {
            try {
                val a = Supa.select("videos", "select=id,likes_count&user_id=eq.${m.id}")
                statVideos = a.length()
                var sum = 0
                for (i in 0 until a.length()) sum += a.getJSONObject(i).int("likes_count")
                statLikes = sum
            } catch (e: Exception) { }
        }
    }

    // ================= e-mail verification =================
    fun openVerify() {
        verifyShow = true; verifyErr = ""
        sendCode()
    }

    fun verifyPrompt(key: String) {
        toast(tr(key)); openVerify()
    }

    fun sendCode() {
        viewModelScope.launch {
            try {
                val r = JSONObject(Supa.rpc("send_verification_code"))
                when {
                    r.optBoolean("already") -> markVerified(false)
                    r.optBoolean("ok") -> {
                        verifySub = trf("verify_sub", "email" to (me?.email ?: ""))
                        startVerifyCooldown(60)
                    }
                    r.has("wait") -> {
                        verifySub = tr("verify_wait")
                        startVerifyCooldown(r.optInt("wait", 60))
                    }
                }
            } catch (e: Exception) {
                verifyErr = friendly(e)
            }
        }
    }

    private fun startVerifyCooldown(sec: Int) {
        verifyCooldown = sec
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            while (verifyCooldown > 0) { delay(1000); verifyCooldown-- }
        }
    }

    fun confirmCode(code: String) {
        val digits = code.filter { it.isDigit() }
        if (digits.length != 6) { verifyErr = tr("code_hint"); return }
        verifyBusy = true; verifyErr = ""
        viewModelScope.launch {
            try {
                val r = JSONObject(Supa.rpc("verify_email_code", JSONObject().put("p_code", digits)))
                if (r.optBoolean("ok")) markVerified(true)
                else verifyErr = when (r.str("error")) {
                    "wrong" -> trf("code_wrong", "left" to r.optInt("left", 0).toString())
                    "expired" -> tr("code_expired")
                    "too_many" -> tr("code_many")
                    "no_code" -> tr("code_none")
                    else -> tr("err_generic")
                }
            } catch (e: Exception) {
                verifyErr = friendly(e)
            } finally {
                verifyBusy = false
            }
        }
    }

    private fun markVerified(announce: Boolean) {
        me = me?.copy(verified = true)
        verifyShow = false
        if (announce) toast(tr("verified_ok"))
    }

    // ================= comments & gifts =================
    fun openComments(id: String? = null) {
        val vid = id ?: currentVideoId ?: videos.firstOrNull()?.id ?: return
        commentsFor = vid
        comments = emptyList()
        sheet = Sheet.Comments
        loadComments()
    }

    private fun loadComments() {
        val vid = commentsFor ?: return
        viewModelScope.launch {
            commentsLoading = true
            try {
                val a = Supa.select("comments", "select=*&video_id=eq.$vid&order=created_at.desc&limit=100")
                comments = (0 until a.length()).map { a.getJSONObject(it).toComment() }
            } catch (e: Exception) {
                toast(friendly(e))
            } finally {
                commentsLoading = false
            }
        }
    }

    fun sendComment(text: String, onOk: () -> Unit) {
        val m = me ?: run { showAuth(true); return }
        val t = text.trim()
        val vid = commentsFor ?: return
        if (t.isEmpty()) return
        if (!m.verified) { verifyPrompt("verify_to_comment"); return }
        viewModelScope.launch {
            try {
                Supa.insert("comments", JSONObject().put("video_id", vid).put("user_id", m.id).put("username", m.name).put("text", t.take(500)))
                onOk()
                bumpComments(vid)
                loadComments()
            } catch (e: Exception) {
                toast(friendly(e))
            }
        }
    }

    private fun bumpComments(vid: String) {
        val i = videos.indexOfFirst { it.id == vid }
        if (i >= 0) videos[i] = videos[i].copy(comments = videos[i].comments + 1)
    }

    fun openGifts() {
        if (me == null) { showAuth(true); return }
        giftOpen = true
    }

    fun sendGift(g: Gift) {
        val m = me ?: run { showAuth(true); return }
        val vid = commentsFor ?: return
        if (!m.verified) { verifyPrompt("verify_to_gift"); return }
        if (m.coins < g.price) { toast(tr("gift_nocoins")); return }
        viewModelScope.launch {
            val newBal = m.coins - g.price
            try {
                Supa.update("profiles", "id=eq.${m.id}", JSONObject().put("coins", newBal))
            } catch (e: Exception) { toast(friendly(e)); return@launch }
            try {
                Supa.insert(
                    "comments",
                    JSONObject().put("video_id", vid).put("user_id", m.id).put("username", m.name)
                        .put("text", "🎁 ${g.emoji} ${tr(g.nameKey)}").put("is_gift", true)
                )
                me = me?.copy(coins = newBal)
                fxEmoji = g.emoji; fxTick++
                toast("${g.emoji} ${tr("gift_sent")}")
                bumpComments(vid)
                loadComments()
            } catch (e: Exception) {
                try { Supa.update("profiles", "id=eq.${m.id}", JSONObject().put("coins", m.coins)) } catch (x: Exception) { }
                toast(friendly(e))
            }
        }
    }

    // ================= search & lists =================
    fun search(q: String) {
        val s = q.trim().replace(Regex("[%,()*\\\\]"), " ").trim()
        if (s.isEmpty()) { searchResults = emptyList(); return }
        viewModelScope.launch {
            searching = true
            try {
                val words = s.split(Regex("[\\s#]+")).filter { it.isNotBlank() }.take(5).ifEmpty { listOf(s) }
                val cond = words.joinToString(",") { "username.ilike.*$it*,caption.ilike.*$it*" }
                val or = URLEncoder.encode("($cond)", "UTF-8").replace("+", "%20")
                val a = Supa.select("videos", "select=*&mod_status=neq.rejected&or=$or&order=created_at.desc&limit=30")
                searchResults = a.toVideos()
            } catch (e: Exception) {
                toast(friendly(e))
            } finally {
                searching = false
            }
        }
    }

    fun openList(kind: ListKind) {
        val m = me ?: run { showAuth(true); return }
        listKind = kind; listVideos = emptyList()
        viewModelScope.launch {
            try {
                listVideos = if (kind == ListKind.Mine) {
                    Supa.select("videos", "select=*&user_id=eq.${m.id}&order=created_at.desc&limit=100").toVideos()
                } else {
                    val l = Supa.select("likes", "select=video_id&user_id=eq.${m.id}&order=created_at.desc&limit=100")
                    val ids = (0 until l.length()).map { l.getJSONObject(it).str("video_id") }
                    if (ids.isEmpty()) emptyList()
                    else Supa.select("videos", "select=*&id=in.(${ids.joinToString(",")})").toVideos()
                }
            } catch (e: Exception) {
                toast(friendly(e))
            }
        }
    }

    fun deleteVideo(v: Video) {
        val m = me ?: return
        confirm = ConfirmSpec(tr("confirm_del_video")) {
            viewModelScope.launch {
                try {
                    Supa.delete("videos", "id=eq.${v.id}&user_id=eq.${m.id}")
                    try { Supa.removeB2(v.url) } catch (e: Exception) { }
                    if (v.url.contains("/videos/")) {
                        try { Supa.removeObject(v.url.substringAfter("/videos/").substringBefore("?")) } catch (e: Exception) { }
                    }
                    listVideos = listVideos.filter { it.id != v.id }
                    videos.removeAll { it.id == v.id }
                    toast(tr("deleted")); refreshStats()
                } catch (e: Exception) { toast(friendly(e)) }
            }
        }
    }

    // ================= account =================
    fun askName() {
        val m = me ?: return
        input = InputSpec(tr("new_name"), tr("your_name"), false, m.name) { v ->
            if (v.length < 2 || v.length > 24) { toast(tr("name_len")); return@InputSpec }
            viewModelScope.launch {
                try {
                    Supa.update("profiles", "id=eq.${m.id}", JSONObject().put("name", v))
                    me = me?.copy(name = v); toast(tr("name_saved"))
                } catch (e: Exception) { toast(friendly(e)) }
            }
        }
    }

    fun askPassword() {
        input = InputSpec(tr("new_pass"), tr("password"), true, "") { v ->
            if (v.length < 6) { toast(tr("pass_short")); return@InputSpec }
            viewModelScope.launch {
                try { Supa.updatePassword(v); toast(tr("pass_saved")) } catch (e: Exception) { toast(friendly(e)) }
            }
        }
    }

    fun askSupport() {
        val m = me ?: return
        input = InputSpec(tr("m_support"), tr("support_ph"), false, "") { v ->
            if (v.length < 3) return@InputSpec
            viewModelScope.launch {
                try {
                    Supa.insert("support_tickets", JSONObject().put("user_id", m.id).put("subject", "support").put("message", v.take(2000)))
                    toast(tr("support_sent"))
                } catch (e: Exception) { toast(friendly(e)) }
            }
        }
    }

    fun setAvatar(emoji: String?) {
        val m = me ?: return
        avatarOpen = false
        viewModelScope.launch {
            try {
                Supa.update("profiles", "id=eq.${m.id}", JSONObject().put("avatar", emoji ?: JSONObject.NULL))
                me = me?.copy(avatar = emoji)
            } catch (e: Exception) { toast(friendly(e)) }
        }
    }

    fun claimDaily() {
        val m = me ?: run { showAuth(true); return }
        val today = LocalDate.now().toString()
        val last = Store.str("daily_last")
        if (last == today) { toast(tr("daily_done")); return }
        var streak = if (last == LocalDate.now().minusDays(1).toString()) Store.int("daily_streak") + 1 else 1
        if (streak > 7) streak = 1
        val bonus = 10 * streak
        viewModelScope.launch {
            try {
                Supa.update("profiles", "id=eq.${m.id}", JSONObject().put("coins", m.coins + bonus))
                me = me?.copy(coins = m.coins + bonus)
                Store.put("daily_last", today); Store.put("daily_streak", streak)
                toast(trf("daily_got", "bonus" to bonus.toString(), "day" to streak.toString()))
            } catch (e: Exception) { toast(friendly(e)) }
        }
    }

    private suspend fun dataJson(): JSONObject {
        val m = me!!
        val vids: JSONArray = Supa.select("videos", "select=id,url,caption,likes_count,created_at&user_id=eq.${m.id}")
        return JSONObject().put("profile", JSONObject().put("id", m.id).put("email", m.email).put("name", m.name).put("coins", m.coins))
            .put("videos", vids).put("exported_at", System.currentTimeMillis())
    }

    fun backup() {
        val m = me ?: run { showAuth(true); return }
        viewModelScope.launch {
            try {
                Supa.insert("user_backups", JSONObject().put("user_id", m.id).put("data", dataJson()))
                toast(tr("backup_done"))
            } catch (e: Exception) { toast(friendly(e)) }
        }
    }

    fun exportData() {
        if (me == null) { showAuth(true); return }
        viewModelScope.launch {
            try {
                val text = dataJson().toString(2)
                val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                ctx.startActivity(Intent.createChooser(i, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) { toast(friendly(e)) }
        }
    }

    fun clearCache() {
        try {
            ctx.imageLoader.memoryCache?.clear()
            ctx.imageLoader.diskCache?.clear()
            ctx.cacheDir.listFiles()?.forEach { if (it.isFile) it.delete() }
        } catch (e: Exception) { }
        toast(tr("cache_cleared"))
    }

    fun shareApp() {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, tr("shared_text") + " " + Config.SITE_URL)
        }
        ctx.startActivity(Intent.createChooser(i, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun askDeleteAccount() {
        if (me == null) { showAuth(true); return }
        confirm = ConfirmSpec(tr("confirm_delete")) {
            viewModelScope.launch {
                try {
                    Supa.rpc("delete_my_account")
                    Supa.clear(); me = null; liked = emptySet(); closeAll()
                    toast(tr("account_deleted"))
                } catch (e: Exception) { toast(friendly(e)) }
            }
        }
    }

    // ================= upload =================
    fun requestPick() {
        val m = me ?: run { showAuth(true); return }
        if (!m.verified) { verifyPrompt("verify_to_upload"); return }
        pickTick++
    }

    var pending by mutableStateOf(listOf<Uri>())
    var author by mutableStateOf<String?>(null)
    private var newCaption = ""

    fun uploadAll(uris: List<Uri>) { pending = uris }

    fun publish(desc: String, tags: String, music: Uri?) {
        val t = tags.split(Regex("[\\s,#]+")).filter { it.isNotBlank() }.joinToString(" ") { "#$it" }
        newCaption = "${desc.trim()} $t".trim()
        Compress.music = music
        val uris = pending
        pending = emptyList()
        startUpload(uris)
    }

    private fun startUpload(uris: List<Uri>) {
        val m = me ?: return
        if (uris.isEmpty()) return
        viewModelScope.launch {
            for ((idx, uri) in uris.withIndex()) {
                up = UploadUi(active = true, text = tr("uploading"), sub = tr("upload_wait") + if (uris.size > 1) "  (${idx + 1}/${uris.size})" else "")
                try {
                    uploadOne(uri, m)
                } catch (e: Exception) {
                    val msg = if (e is CompressException) friendly(e) else friendly(e)
                    up = UploadUi(active = true, error = true, text = "⚠️", sub = msg)
                    return@launch
                }
            }
            up = UploadUi(active = true, done = true, text = tr("approved"))
            loadVideos()
        }
    }

    private suspend fun uploadOne(uri: Uri, m: Me) {
        val mime = ctx.contentResolver.getType(uri) ?: ""
        val isImage = mime.startsWith("image/")
        var size = 0L
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) size = c.getLong(0)
        }
        if (size > Config.MAX_INPUT_BYTES) throw CompressException("too_big_in")
        up = up.copy(sub = tr("compressing"), progress = 0f)
        val file: File = if (isImage) Compress.image(ctx, uri) { p -> up = up.copy(progress = p * 0.5f) }
        else Compress.video(ctx, uri) { p -> up = up.copy(progress = p * 0.5f) }
        try {
            if (file.length() > Config.MAX_UPLOAD_BYTES) throw CompressException("too_big_out")
            up = up.copy(sub = tr("uploading_file"))
            val name = "${System.currentTimeMillis()}_${file.name}"
            val url = Supa.uploadMedia(name, file, if (isImage) "image/webp" else "video/mp4") { p -> up = up.copy(progress = 0.5f + p * 0.5f) }
            Supa.insert(
                "videos",
                JSONObject().put("url", url).put("user_id", m.id).put("username", m.name)
                    .put("user_email", m.email).put("caption", newCaption).put("mod_status", "approved").put("mod_score", 10)
                    .put("likes_count", 0).put("comments_count", 0)
            )
        } finally {
            file.delete()
        }
    }

    fun closeUpload() { up = UploadUi() }

    // ================= navigation =================
    fun closeAll() {
        sheet = null; menuOpen = false; langOpen = false; avatarOpen = false; giftOpen = false; listKind = null
    }

    /** @return true when something was closed. */
    fun back(): Boolean {
        when {
            input != null -> input = null
            confirm != null -> confirm = null
            verifyShow -> verifyShow = false
            authShow -> authShow = false
            up.active && (up.error || up.done) -> closeUpload()
            avatarOpen -> avatarOpen = false
            langOpen -> langOpen = false
            listKind != null -> listKind = null
            menuOpen -> menuOpen = false
            giftOpen -> giftOpen = false
            sheet != null -> sheet = null
            else -> return false
        }
        return true
    }
}


// ======================================================================
// Config
// ======================================================================
object Config {
    const val SUPABASE_URL = com.ultranova.app.BuildVars.SUPABASE_URL
    const val SUPABASE_KEY = com.ultranova.app.BuildVars.SUPABASE_PUBLISHABLE_KEY
    const val VERIFIED_EMAIL = "m4diyedil@outlook.com"
    const val SITE_URL = "https://ultranova.nova-nv.top/"
    const val MAX_UPLOAD_BYTES = 10L * 1024 * 1024
    const val MAX_INPUT_BYTES = 300L * 1024 * 1024
}
