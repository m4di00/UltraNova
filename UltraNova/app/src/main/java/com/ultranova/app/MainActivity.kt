package com.ultranova.app

import android.app.Activity
import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultranova.app.ui.Extras
import com.ultranova.app.ui.AccountSheet
import com.ultranova.app.ui.AuthDialog
import com.ultranova.app.ui.AvatarSheet
import com.ultranova.app.ui.BottomNav
import com.ultranova.app.ui.CommentsSheet
import com.ultranova.app.ui.ConfirmDialog
import com.ultranova.app.ui.Design
import com.ultranova.app.ui.DesignFlash
import com.ultranova.app.ui.FeedScreen
import com.ultranova.app.ui.GiftFx
import com.ultranova.app.ui.GiftSheet
import com.ultranova.app.ui.InputDialog
import com.ultranova.app.ui.LangSheet
import com.ultranova.app.ui.LocalPal
import com.ultranova.app.ui.LocalTilt
import com.ultranova.app.ui.MenuPopup
import com.ultranova.app.ui.SearchSheet
import com.ultranova.app.ui.ToastHost
import com.ultranova.app.ui.TopBar
import com.ultranova.app.ui.UltraTheme
import com.ultranova.app.ui.UploadOverlay
import com.ultranova.app.ui.VerifyDialog
import com.ultranova.app.ui.VideoListSheet
import com.ultranova.app.ui.navHeight
import com.ultranova.app.ui.rememberTilt

private val authUri = androidx.compose.runtime.mutableStateOf<android.net.Uri?>(null)
private val linkId = androidx.compose.runtime.mutableStateOf<String?>(null)

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        readLink(intent)
    }

    private fun readLink(i: android.content.Intent?) {
        val data = i?.data?.takeIf { it.scheme == "ultranova" } ?: return
        if (data.host == "auth") { authUri.value = data; return }
        val code = data.lastPathSegment ?: return
        if (code.matches(Regex("[0-9a-f]{32}")))
            linkId.value = code.replaceFirst(Regex("(.{8})(.{4})(.{4})(.{4})"), "$1-$2-$3-$4-")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        readLink(intent)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT)
        )
        setContent { UltraNovaApp() }
        // the update started fine if we are still alive after a few seconds
        window.decorView.postDelayed({ java.io.File(codeCacheDir, "booting").delete() }, 5000)
    }
}

@Composable
fun UltraNovaApp(vm: AppVM = viewModel()) {
    val authCtx = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(authUri.value) {
        authUri.value?.let { vm.finishGoogle(authCtx, it); authUri.value = null }
    }
    androidx.compose.runtime.LaunchedEffect(linkId.value, vm.videos.size) {
        val id = linkId.value
        if (id != null && vm.videos.isNotEmpty()) {
            vm.goToVideo(id)
            linkId.value = null
        }
    }
    val tilt = rememberTilt()
    UltraTheme(vm.design, vm.dark) {
        CompositionLocalProvider(LocalTilt provides tilt) {
            val pal = LocalPal.current

            val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
                vm.uploadAll(uris)
            }
            LaunchedEffect(vm.pickTick) {
                if (vm.pickTick > 0) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            }

            val overlayOpen = vm.input != null || vm.confirm != null || vm.verifyShow || vm.authShow || vm.avatarOpen ||
                vm.langOpen || vm.listKind != null || vm.menuOpen || vm.giftOpen || vm.sheet != null
            val anythingOpen = overlayOpen || (vm.up.active && (vm.up.error || vm.up.done))
            BackHandler(enabled = anythingOpen) { vm.back() }

            // Liquid Glass: the feed softly blurs behind sheets
            val blurTarget = if (vm.design == Design.Glass && (overlayOpen || vm.up.active)) 14.dp else 0.dp
            val blurDp by animateDpAsState(blurTarget, tween(350), label = "feedBlur")

            Box(Modifier.fillMaxSize().background(pal.bg)) {
                Box(Modifier.fillMaxSize().then(if (blurDp > 0.5.dp) Modifier.blur(blurDp) else Modifier)) {
                    FeedScreen(vm, bottomPad = navHeight() + 8.dp)
                    Extras(vm)
                    TopBar(vm)
                }
                BottomNav(vm)

                CommentsSheet(vm)
                SearchSheet(vm)
                AccountSheet(vm)
                GiftSheet(vm)
                MenuPopup(vm)
                VideoListSheet(vm)
                LangSheet(vm)
                AvatarSheet(vm)

                AuthDialog(vm)
                VerifyDialog(vm)
                InputDialog(vm)
                ConfirmDialog(vm)
                UploadOverlay(vm)
                GiftFx(vm)
                ToastHost(vm)
                DesignFlash(vm.design)
            }
        }
    }
}
