package uz.ttpu.notesroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import uz.ttpu.notesroom.ui.DebugScreen
import uz.ttpu.notesroom.ui.NoteScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var debug by rememberSaveable { mutableStateOf(false) }
                Column(Modifier.safeDrawingPadding()) {
                    TextButton(onClick = { debug = !debug }) {
                        Text(if (debug) "Back to notes" else "Debug screen")
                    }
                    if (debug) DebugScreen() else NoteScreen()
                }
            }
        }
    }
}
