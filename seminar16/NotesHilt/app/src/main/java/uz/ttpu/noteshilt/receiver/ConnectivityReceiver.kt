package uz.ttpu.noteshilt.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import uz.ttpu.noteshilt.log.Logger
import javax.inject.Inject

// Registered in MainActivity for airplane mode changes
@AndroidEntryPoint
class ConnectivityReceiver : BroadcastReceiver() {

    @Inject
    lateinit var logger: Logger

    override fun onReceive(context: Context, intent: Intent) {
        // The Hilt Gradle plugin changes the parent class to Hilt_ConnectivityReceiver,
        // and its onReceive injects the fields first. That is why logger is ready here.
        logger.log("Broadcast: ${intent.action}")
    }
}
