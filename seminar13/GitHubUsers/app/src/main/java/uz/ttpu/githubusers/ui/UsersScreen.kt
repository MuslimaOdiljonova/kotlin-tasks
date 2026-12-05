package uz.ttpu.githubusers.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun UsersScreen(modifier: Modifier = Modifier, vm: UsersViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val selected by vm.selected.collectAsStateWithLifecycle()
    val tries by vm.tries.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.load() }

    Column(modifier.fillMaxSize().padding(16.dp)) {

        // Debug button for the 404 case
        OutlinedButton(onClick = { vm.openUser("no-such-login-xyz") }) {
            Text("Debug: load unknown user")
        }
        Spacer(Modifier.height(8.dp))

        when (val s = state) {
            is UiState.Loading -> CircularProgressIndicator()

            is UiState.Error -> {
                Text(s.message)
                Spacer(Modifier.height(8.dp))
                if (tries < 3) {
                    Button(onClick = { vm.retry() }) { Text("Retry") }
                } else {
                    Button(onClick = {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }) { Text("Open Wi-Fi settings") }
                }
            }

            is UiState.Success -> LazyColumn {
                items(s.users, key = { it.id }) { user ->
                    Column(
                        Modifier
                            .clickable { vm.openUser(user.login) }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(user.login)
                        if (selected?.login == user.login) {
                            Text("id: ${selected?.id}")
                            Text("avatarUrl: ${selected?.avatarUrl}")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
