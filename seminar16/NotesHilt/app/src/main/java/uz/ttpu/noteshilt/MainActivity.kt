package uz.ttpu.noteshilt

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import uz.ttpu.noteshilt.demo.A
import uz.ttpu.noteshilt.demo.NoScope
import uz.ttpu.noteshilt.demo.RetainedThing
import uz.ttpu.noteshilt.demo.SingletonThing
import uz.ttpu.noteshilt.log.Logger
import uz.ttpu.noteshilt.receiver.ConnectivityReceiver
import uz.ttpu.noteshilt.ui.DraftViewModel
import uz.ttpu.noteshilt.ui.EditBodyScreen
import uz.ttpu.noteshilt.ui.EditTitleScreen
import uz.ttpu.noteshilt.ui.NoteDetailScreen
import uz.ttpu.noteshilt.ui.NoteListScreen
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var logger: Logger

    // Q9: two fields of the same type
    @Inject lateinit var a1: A
    @Inject lateinit var a2: A

    // Q16
    @Inject lateinit var noScope: NoScope
    @Inject lateinit var singleton: SingletonThing
    @Inject lateinit var retained: RetainedThing

    private val receiver = ConnectivityReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logger.log("MainActivity created")
        logger.log("a1 === a2: ${a1 === a2}")

        ContextCompat.registerReceiver(
            this, receiver,
            IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Box(Modifier.safeDrawingPadding()) { AppNav() }
            }
        }
    }

    override fun onDestroy() {
        unregisterReceiver(receiver)
        super.onDestroy()
    }
}

@androidx.compose.runtime.Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "list") {
        composable("list") {
            NoteListScreen(
                onOpen = { id -> nav.navigate("note/$id") },
                onNewDraft = { nav.navigate("edit") }
            )
        }
        composable("note/{noteId}", arguments = listOf(navArgument("noteId") { type = NavType.LongType })) {
            NoteDetailScreen()
        }
        // Nested graph: both screens share one DraftViewModel
        navigation(startDestination = "edit_title", route = "edit") {
            composable("edit_title") { entry ->
                val parent = remember(entry) { nav.getBackStackEntry("edit") }
                val vm: DraftViewModel = hiltViewModel(parent)
                EditTitleScreen(vm, onNext = { nav.navigate("edit_body") })
            }
            composable("edit_body") { entry ->
                val parent = remember(entry) { nav.getBackStackEntry("edit") }
                val vm: DraftViewModel = hiltViewModel(parent)
                EditBodyScreen(vm, onDone = { nav.popBackStack("list", inclusive = false) })
            }
        }
    }
}
