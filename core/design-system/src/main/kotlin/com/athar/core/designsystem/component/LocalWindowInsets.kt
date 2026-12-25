package com.athar.core.designsystem.component

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The status-bar inset as read *outside* the Scaffold's consumed-inset subtree. AtharApp
 * provides it so a surface (e.g. [AtharCanopy]) can draw up behind the status bar even though
 * `consumeWindowInsets(padding)` zeroes `WindowInsets.statusBars` inside the NavHost.
 */
val LocalStatusBarInset = compositionLocalOf<Dp> { 0.dp }
