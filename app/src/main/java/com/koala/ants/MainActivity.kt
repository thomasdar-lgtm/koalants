package com.koala.ants

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface Screen {
    data object Home : Screen
    data class Colony(val id: String) : Screen
    data class Sheet(val key: String) : Screen
    data object Stages : Screen
    data class Gallery(val id: String) : Screen
}

enum class Tab { Colonies, Fiches }

/** Fenêtre d'édition d'une entrée du journal. */
class EntryEdit(val colonyId: String, val kind: Kind, val entry: Entry?)

class AppState(val ctx: Context, val scope: CoroutineScope) {
    val store = Store(ctx)
    val upd = UpdateState()
    var screen by mutableStateOf<Screen>(Screen.Home)
    var tab by mutableStateOf(Tab.Colonies)
    /** Colonie en cours d'édition ; `newColony` pour une création. */
    var editColony by mutableStateOf<com.koala.ants.Colony?>(null)
    var newColony by mutableStateOf(false)
    var editEntry by mutableStateOf<EntryEdit?>(null)
    var photo by mutableStateOf<String?>(null)
    /** Colonie de la photo ouverte : permet « Mettre en couverture ». */
    var photoColony by mutableStateOf<String?>(null)

    fun openPhoto(name: String, colonyId: String? = null) { photo = name; photoColony = colonyId }
    var busy by mutableStateOf<String?>(null)

    fun msg(s: String) = toast(ctx, s)

    fun work(label: String, block: suspend () -> Unit) {
        scope.launch {
            busy = label
            try { block() } catch (e: Throwable) { msg("Échec : ${e.message ?: e.javaClass.simpleName}") } finally { busy = null }
        }
    }

    fun back(): Boolean = when (screen) {
        Screen.Home -> false
        is Screen.Sheet, Screen.Stages -> { screen = Screen.Home; true }
        is Screen.Colony -> { screen = Screen.Home; true }
        is Screen.Gallery -> { screen = Screen.Colony((screen as Screen.Gallery).id); true }
    }

    fun handleIntent(i: Intent?) {
        val id = i?.getStringExtra("colony") ?: return
        if (store.colony(id) == null) return
        screen = if (i.getBooleanExtra("gallery", false)) Screen.Gallery(id) else Screen.Colony(id)
    }
}

class MainActivity : ComponentActivity() {
    val app by lazy { AppState(applicationContext, lifecycleScope) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        runCatching { Reminders.schedule(applicationContext) }
        setContent { KoalantsTheme { App(app) } }
        if (savedInstanceState == null) app.handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        app.handleIntent(intent)
    }
}

@Composable
fun App(app: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val db by app.store.state.collectAsState()

    LaunchedEffect(Unit) { app.upd.info = runCatching { Updater.check() }.getOrNull() }

    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(db.colonies.isNotEmpty()) {
        // On demande l'autorisation des notifications dès qu'il y a une colonie à suivre
        if (db.colonies.isNotEmpty() && Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(ctx)) {
            val prefs = ctx.getSharedPreferences("koalants", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notifAsked", false)) {
                prefs.edit().putBoolean("notifAsked", true).apply()
                notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val backup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { u ->
        if (u != null) app.work("Sauvegarde…") {
            withContext(Dispatchers.IO) { Backup.export(ctx, app.store, u) }
            app.msg("Sauvegarde enregistrée")
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) app.work("Restauration…") {
            val n = withContext(Dispatchers.IO) { Backup.restore(ctx, app.store, u) }
            app.msg(
                when (n) {
                    null -> "Ce fichier n'est pas une sauvegarde Koalants"
                    0 -> "Rien de nouveau : tout est déjà là"
                    else -> "$n colonie${if (n > 1) "s" else ""} restaurée${if (n > 1) "s" else ""}"
                }
            )
        }
    }

    val menu = MenuActions(
        backup = { backup.launch("Koalants-sauvegarde-${SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH).format(Date())}.zip") },
        restore = { restore.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
        checkUpdate = {
            scope.launch {
                val r = runCatching { Updater.check() }
                r.onSuccess { app.upd.info = it; if (it == null) app.msg("Koalants ${BuildConfig.VERSION_NAME} est à jour") }
                r.onFailure { app.msg("Pas de connexion pour vérifier les mises à jour") }
            }
        },
        notifs = {
            if (Reminders.canNotify(ctx)) app.msg("Rappels actifs : vérification chaque jour vers ${Reminders.HOUR} h")
            else if (Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
    )

    BackHandler(enabled = app.screen != Screen.Home) { app.back() }

    Box(Modifier.fillMaxSize().background(BgBrush)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            UpdateBanner(app.upd)
            AnimatedContent(
                targetState = app.screen,
                transitionSpec = {
                    if (targetState != Screen.Home) (slideInHorizontally { it / 4 } + fadeIn()) togetherWith fadeOut()
                    else fadeIn() togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                },
                label = "screen",
            ) { s ->
                when (s) {
                    Screen.Home -> HomeScreen(app, db, menu)
                    is Screen.Colony -> ColonyScreen(app, db, s.id)
                    is Screen.Sheet -> SheetScreen(app, s.key)
                    Screen.Stages -> StagesScreen(app)
                    is Screen.Gallery -> GalleryScreen(app, db, s.id)
                }
            }
        }
    }

    if (app.newColony || app.editColony != null) ColonyDialog(app)
    app.editEntry?.let { EntryDialog(app, it) }
    app.photo?.let { PhotoViewer(app, it) }
    app.busy?.let { BusyOverlay(it, null) }
}

class MenuActions(val backup: () -> Unit, val restore: () -> Unit, val checkUpdate: () -> Unit, val notifs: () -> Unit)
