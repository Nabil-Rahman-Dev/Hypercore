package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Runs [action] every time the screen comes back to the foreground (e.g. after Settings). */
@Composable
fun OnResume(action: () -> Unit) {
  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { action() }
}
