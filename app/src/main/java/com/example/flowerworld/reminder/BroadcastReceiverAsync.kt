package com.example.flowerworld.reminder

import android.content.BroadcastReceiver
import android.content.Context
import com.example.flowerworld.FlowerWorldApp
import com.example.flowerworld.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Runs [block] in the app container off the main thread, keeping the receiver alive until it ends. */
internal fun BroadcastReceiver.launchAsync(context: Context, block: suspend (AppContainer) -> Unit) {
    val pending = goAsync()
    val container = (context.applicationContext as FlowerWorldApp).container
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
        try {
            block(container)
        } finally {
            pending.finish()
        }
    }
}
