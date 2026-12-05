package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

/** True when the user picked Bangla in Settings. */
val LocalBangla = compositionLocalOf { false }

/** Returns the Bangla text when Bangla is selected, otherwise English. */
@Composable
fun tr(en: String, bn: String): String = if (LocalBangla.current) bn else en
