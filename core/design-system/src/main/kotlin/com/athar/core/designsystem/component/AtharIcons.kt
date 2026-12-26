package com.athar.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The icon vocabulary of the Aurum redesign. Features reference these names instead of the
 * Material icon pack directly, so swapping the pack (or drawing bespoke glyphs later) is a
 * one-file change. Directional icons (chevron, back) are auto-mirrored by Compose in RTL.
 */
enum class AtharIcon {
    Home, Trends, Target, Settings, Plus, ChevronForward, Back, Info, Globe, Coins, Calendar,
    SunMoon, Message, Zap, Archive, Swap, Hash, Tag, Store, Sparkles, Wallet, Bank, History,
    Activity, Download, Bug, Heart, File, Table, Receipt, Users, Refresh, Inbox, Eye, Search,
    Check, Close, Lock, Alert,
}

val AtharIcon.image: ImageVector
    get() = when (this) {
        AtharIcon.Home -> Icons.Outlined.Home
        AtharIcon.Trends -> Icons.Outlined.TrendingUp
        AtharIcon.Target -> Icons.Outlined.TrackChanges
        AtharIcon.Settings -> Icons.Outlined.Settings
        AtharIcon.Plus -> Icons.Outlined.Add
        AtharIcon.ChevronForward -> Icons.AutoMirrored.Outlined.KeyboardArrowRight
        AtharIcon.Back -> Icons.AutoMirrored.Outlined.ArrowBack
        AtharIcon.Info -> Icons.Outlined.Info
        AtharIcon.Globe -> Icons.Outlined.Language
        AtharIcon.Coins -> Icons.Outlined.MonetizationOn
        AtharIcon.Calendar -> Icons.Outlined.CalendarMonth
        AtharIcon.SunMoon -> Icons.Outlined.LightMode
        AtharIcon.Message -> Icons.Outlined.ChatBubbleOutline
        AtharIcon.Zap -> Icons.Outlined.Bolt
        AtharIcon.Archive -> Icons.Outlined.Archive
        AtharIcon.Swap -> Icons.Outlined.SwapVert
        AtharIcon.Hash -> Icons.Outlined.Numbers
        AtharIcon.Tag -> Icons.Outlined.Label
        AtharIcon.Store -> Icons.Outlined.Storefront
        AtharIcon.Sparkles -> Icons.Outlined.AutoAwesome
        AtharIcon.Wallet -> Icons.Outlined.AccountBalanceWallet
        AtharIcon.Bank -> Icons.Outlined.AccountBalance
        AtharIcon.History -> Icons.Outlined.History
        AtharIcon.Activity -> Icons.Outlined.Timeline
        AtharIcon.Download -> Icons.Outlined.Download
        AtharIcon.Bug -> Icons.Outlined.BugReport
        AtharIcon.Heart -> Icons.Outlined.FavoriteBorder
        AtharIcon.File -> Icons.Outlined.Description
        AtharIcon.Table -> Icons.Outlined.TableChart
        AtharIcon.Receipt -> Icons.Outlined.ReceiptLong
        AtharIcon.Users -> Icons.Outlined.Group
        AtharIcon.Refresh -> Icons.Outlined.Refresh
        AtharIcon.Inbox -> Icons.Outlined.Inbox
        AtharIcon.Eye -> Icons.Outlined.Visibility
        AtharIcon.Search -> Icons.Outlined.Search
        AtharIcon.Check -> Icons.Outlined.Check
        AtharIcon.Close -> Icons.Outlined.Close
        AtharIcon.Lock -> Icons.Outlined.Lock
        AtharIcon.Alert -> Icons.Outlined.WarningAmber
    }
