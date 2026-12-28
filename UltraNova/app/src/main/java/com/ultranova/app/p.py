def sub(f,a,b):
    s=open(f).read(); assert s.count(a)==1,(f,a); open(f,'w').write(s.replace(a,b))
A='AppVM.kt';C='media/Compress.kt';U='ui/UI.kt'
sub(A,'    fun uploadAll(uris: List<Uri>) {\n','''    var pending by mutableStateOf(listOf<Uri>())
    var author by mutableStateOf<String?>(null)
    private var newCaption = ""

    fun uploadAll(uris: List<Uri>) { pending = uris }

    fun publish(desc: String, tags: String, music: Uri?) {
        val t = tags.split(Regex("[\\\\s,#]+")).filter { it.isNotBlank() }.joinToString(" ") { "#$it" }
        newCaption = "${desc.trim()} $t".trim()
        Compress.music = music
        val uris = pending
        pending = emptyList()
        startUpload(uris)
    }

    private fun startUpload(uris: List<Uri>) {
''')
sub(A,'put("caption", "")','put("caption", newCaption)')
sub(A,'val or = URLEncoder.encode("(username.ilike.*$s*,caption.ilike.*$s*)", "UTF-8")','''val words = s.split(Regex("[\\\\s#]+")).filter { it.isNotBlank() }.take(5).ifEmpty { listOf(s) }
                val cond = words.joinToString(",") { "username.ilike.*$it*,caption.ilike.*$it*" }
                val or = URLEncoder.encode("($cond)", "UTF-8")''')
sub(C,'var shortSide = 720\n','var shortSide = 720\n') if False else None
sub(C,'    private suspend fun transformOnce(','    var music: Uri? = null\n\n    private suspend fun transformOnce(')
sub(C,'val item = EditedMediaItem.Builder(MediaItem.fromUri(uri))\n','val track = music\n        val item = EditedMediaItem.Builder(MediaItem.fromUri(uri))\n            .setRemoveAudio(track != null)\n')
sub(C,'transformer.start(item, out.absolutePath)','''if (track == null) transformer.start(item, out.absolutePath)
        else {
            // the chosen mp3 replaces the sound, loops to the video length and is re-encoded to AAC
            val sound = EditedMediaItem.Builder(MediaItem.fromUri(track)).build()
            transformer.start(
                Composition.Builder(EditedMediaItemSequence(listOf(item)), EditedMediaItemSequence(listOf(sound), true)).build(),
                out.absolutePath
            )
        }''')
sub(C,'import androidx.media3.transformer.EditedMediaItem\n','import androidx.media3.transformer.EditedMediaItem\nimport androidx.media3.transformer.EditedMediaItemSequence\n')
sub(U,'Text("@" + v.username.ifEmpty { "user" }, color = Color.White,','Text("@" + v.username.ifEmpty { "user" }, modifier = Modifier.clickable { vm.author = v.userId }, color = Color.White,')
