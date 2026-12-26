package com.minevra.wordbook.ui

import android.content.Context
import android.content.Intent
import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import kotlin.math.roundToInt
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.AppMetadata
import com.minevra.wordbook.data.ReminderSettings
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.TrashedEntry
import com.minevra.wordbook.data.UserProfile
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordbookSnapshot
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsSubPage {
    MAIN,
    APPEARANCE,
    PREFERENCES,
    DATA,
    TAGS,
    VERSIONS,
    TRASH,
    SUPPORT,
    ABOUT,
    CHANGELOG
}

data class ProfileAvatarOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

val PROFILE_AVATAR_OPTIONS: List<ProfileAvatarOption> = listOf(
    ProfileAvatarOption("book", "Book", Icons.Rounded.MenuBook),
    ProfileAvatarOption("school", "Scholar", Icons.Rounded.School),
    ProfileAvatarOption("brain", "Mind", Icons.Rounded.Psychology),
    ProfileAvatarOption("rocket", "Rocket", Icons.Rounded.RocketLaunch),
    ProfileAvatarOption("bolt", "Spark", Icons.Rounded.Bolt),
    ProfileAvatarOption("explore", "Explore", Icons.Rounded.Explore),
    ProfileAvatarOption("star", "Star", Icons.Rounded.Star),
    ProfileAvatarOption("person", "Reader", Icons.Rounded.Person)
)

fun avatarIconFor(id: String): ImageVector =
    PROFILE_AVATAR_OPTIONS.firstOrNull { it.id == id }?.icon ?: Icons.Rounded.MenuBook

/* ===================== FIRST-LAUNCH / EDIT PROFILE OVERLAY ===================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupOverlay(
    visible: Boolean,
    initialProfile: UserProfile,
    isFirstLaunch: Boolean,
    onSave: (UserProfile) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    var name by remember(visible, initialProfile) {
        mutableStateOf(if (isFirstLaunch && initialProfile.name == "Learner") "" else initialProfile.name)
    }
    var selectedIcon by remember(visible, initialProfile) {
        mutableStateOf(initialProfile.iconId)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(FastMotion.fastTween(130)),
        exit = fadeOut(FastMotion.fastTween(120))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 20.dp)
                        .clip(CircleShape)
                        .background(c.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = avatarIconFor(selectedIcon),
                        contentDescription = null,
                        tint = c.accentInk,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isFirstLaunch) "Welcome to Wordbook" else "Edit Profile",
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isFirstLaunch) {
                            "Choose your display name and an icon for your personal notebook."
                        } else {
                            "Update your display name and profile icon."
                        },
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = c.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "YOUR NAME",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.5.sp,
                        color = c.inkMuted
                    )
                    WarmInputField(
                        value = name,
                        onValueChange = { if (it.length <= 28) name = it },
                        placeholder = "e.g. Yahya, Alex, Reader..."
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CHOOSE AN ICON",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.5.sp,
                        color = c.inkMuted
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PROFILE_AVATAR_OPTIONS.forEach { opt ->
                            val isPicked = opt.id == selectedIcon
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (isPicked) c.accent else c.bgSoft)
                                    .border(
                                        if (isPicked) 1.5.dp else 1.dp,
                                        if (isPicked) c.accent else c.border,
                                        CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedIcon = opt.id
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = opt.icon,
                                    contentDescription = opt.label,
                                    tint = if (isPicked) c.accentInk else c.inkSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isFirstLaunch && onDismiss != null) {
                        SecondaryPillButton(
                            text = "Cancel",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PrimaryPillButton(
                        text = if (isFirstLaunch) "Continue" else "Save Profile",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSave(
                                UserProfile(
                                    name = name.trim().ifBlank { "Learner" },
                                    iconId = selectedIcon,
                                    onboardingDone = true
                                )
                            )
                        },
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
    }
}

/* ===================== FULL-PAGE SETTINGS SCREEN ===================== */

@Composable
fun SettingsFullScreen(
    visible: Boolean,
    userProfile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
    themeOption: AppThemeOption,
    onSelectTheme: (AppThemeOption) -> Unit,
    fontOption: AppFontOption,
    onSelectFont: (AppFontOption) -> Unit,
    headwordFontOption: HeadwordFontOption,
    onSelectHeadwordFont: (HeadwordFontOption) -> Unit,
    fontSizeStep: Int,
    onSelectFontSizeStep: (Int) -> Unit,
    glowEnabled: Boolean,
    onToggleGlow: (Boolean) -> Unit,
    snowEnabled: Boolean = false,
    onToggleSnow: (Boolean) -> Unit = {},
    wordCount: Int,
    isFullDict: Boolean,
    savedEntriesCount: Int,
    tagsCount: Int,
    trashEntries: List<TrashedEntry>,
    onRestoreTrashEntry: (String) -> Unit,
    onDeleteTrashForever: (String) -> Unit,
    onEmptyTrash: () -> Unit,
    sessionSize: Int,
    onSelectSessionSize: (Int) -> Unit,
    dailyXpGoal: Int,
    onSelectDailyXpGoal: (Int) -> Unit,
    soundEffectsEnabled: Boolean = true,
    onToggleSoundEffects: (Boolean) -> Unit = {},
    reminderSettings: ReminderSettings,
    onUpdateReminder: (ReminderSettings) -> Unit,
    snapshots: List<WordbookSnapshot> = emptyList(),
    currentEntries: List<WordEntry> = emptyList(),
    tags: List<TagItem> = emptyList(),
    wordbookSchemaVersion: Int = 2,
    onSelectTagFilter: (String) -> Unit = {},
    onCreateTag: (String) -> Unit = {},
    onRenameTag: (String, String) -> Unit = { _, _ -> },
    onDeleteTag: (String) -> Unit = {},
    onRestoreSnapshot: (WordbookSnapshot) -> Unit = {},
    onCreateManualSnapshot: () -> Unit = {},
    onDeleteSnapshot: (String) -> Unit = {},
    onOpenWordbookUpgrade: () -> Unit = {},
    onRedownloadDict: () -> Unit,
    onOpenImportCenter: () -> Unit,
    onExportBackup: () -> Unit,
    onExportMarkdown: () -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var subPage by remember(visible) { mutableStateOf(SettingsSubPage.MAIN) }
    var showEditProfile by remember(visible) { mutableStateOf(false) }
    var previewingSnapshot by remember(visible) { mutableStateOf<WordbookSnapshot?>(null) }
    var showSettingsTagDialog by remember(visible) { mutableStateOf(false) }
    var editingSettingsTag by remember(visible) { mutableStateOf<TagItem?>(null) }
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminder(reminderSettings.copy(enabled = true))
        } else {
            onShowToast("Notification permission denied")
        }
    }

    BackHandler(enabled = visible) {
        when {
            showSettingsTagDialog -> showSettingsTagDialog = false
            previewingSnapshot != null -> previewingSnapshot = null
            showEditProfile -> showEditProfile = false
            subPage == SettingsSubPage.CHANGELOG -> subPage = SettingsSubPage.ABOUT
            subPage == SettingsSubPage.TRASH ||
                subPage == SettingsSubPage.VERSIONS ||
                subPage == SettingsSubPage.TAGS -> subPage = SettingsSubPage.DATA
            subPage != SettingsSubPage.MAIN -> subPage = SettingsSubPage.MAIN
            else -> onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(FastMotion.fastTween(110)) + slideInHorizontally(
            initialOffsetX = { it / 5 },
            animationSpec = FastMotion.snappySpring()
        ),
        exit = fadeOut(FastMotion.fastTween(100)) + slideOutHorizontally(
            targetOffsetX = { it / 5 },
            animationSpec = FastMotion.fastTween(110)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.bg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallIconButton(
                        icon = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (subPage) {
                                SettingsSubPage.MAIN -> onDismiss()
                                SettingsSubPage.CHANGELOG -> subPage = SettingsSubPage.ABOUT
                                SettingsSubPage.TRASH, SettingsSubPage.VERSIONS, SettingsSubPage.TAGS -> subPage = SettingsSubPage.DATA
                                else -> subPage = SettingsSubPage.MAIN
                            }
                        }
                    )
                    Text(
                        text = when (subPage) {
                            SettingsSubPage.MAIN -> "Settings"
                            SettingsSubPage.APPEARANCE -> "Appearance"
                            SettingsSubPage.PREFERENCES -> "Preferences"
                            SettingsSubPage.DATA -> "Data & Backup"
                            SettingsSubPage.TAGS -> "Tags"
                            SettingsSubPage.VERSIONS -> "Wordbook Versions"
                            SettingsSubPage.TRASH -> "Trash Bin"
                            SettingsSubPage.SUPPORT -> "Support"
                            SettingsSubPage.ABOUT -> "About this app"
                            SettingsSubPage.CHANGELOG -> "Update Logs"
                        },
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (subPage) {
                        SettingsSubPage.MAIN -> {
                            // Top Profile Block (modeled after reference screenshot)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(78.dp)
                                        .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 20.dp)
                                        .clip(CircleShape)
                                        .background(c.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = avatarIconFor(userProfile.iconId),
                                        contentDescription = null,
                                        tint = c.accentInk,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Text(
                                    text = userProfile.name,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(c.bgSoft)
                                        .border(1.dp, c.border, CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showEditProfile = true
                                        }
                                        .padding(horizontal = 16.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Edit profile",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                }
                            }

                            // Main grouped card: Appearance, Preferences, Data, Support
                            SettingsCardGroup {
                                SettingsRowItem(
                                    icon = Icons.Rounded.Palette,
                                    title = "Appearance",
                                    trailingText = themeOption.label,
                                    onClick = { subPage = SettingsSubPage.APPEARANCE }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Tune,
                                    title = "Preferences",
                                    onClick = { subPage = SettingsSubPage.PREFERENCES }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Storage,
                                    title = "Data",
                                    trailingText = "$savedEntriesCount words",
                                    onClick = { subPage = SettingsSubPage.DATA }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Favorite,
                                    title = "Support",
                                    onClick = { subPage = SettingsSubPage.SUPPORT }
                                )
                            }

                            // Separate About card
                            SettingsCardGroup {
                                SettingsRowItem(
                                    icon = Icons.Rounded.Info,
                                    title = "About this app",
                                    trailingText = "v${AppMetadata.CURRENT_VERSION}",
                                    onClick = { subPage = SettingsSubPage.ABOUT }
                                )
                            }
                        }

                        SettingsSubPage.APPEARANCE -> {
                            Text(
                                text = "COLOR THEME",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                AppThemeOption.entries.forEachIndexed { idx, opt ->
                                    val selected = themeOption == opt
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectTheme(opt)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(opt.swatchBg)
                                                    .border(2.dp, opt.swatchPrimary, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (opt.isSnowTheme) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AcUnit,
                                                        contentDescription = "Dynamic Snow Theme",
                                                        tint = opt.swatchPrimary,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(opt.swatchPrimary)
                                                    )
                                                }
                                            }
                                            Column {
                                                Text(
                                                    text = opt.label,
                                                    fontSize = 15.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = c.ink
                                                )
                                                Text(
                                                    text = opt.subtitle,
                                                    fontSize = 12.sp,
                                                    color = c.inkMuted
                                                )
                                            }
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = c.accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    if (idx < AppThemeOption.entries.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                    }
                                }
                            }

                            Text(
                                text = "TEXT SIZE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FormatSize,
                                                contentDescription = null,
                                                tint = c.ink,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Size: ${AppFontScale.labelFor(fontSizeStep)}",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = c.ink
                                            )
                                        }
                                        Text(
                                            text = "${(AppFontScale.multiplierFor(fontSizeStep) * 100).roundToInt()}%",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                    Slider(
                                        value = fontSizeStep.toFloat(),
                                        onValueChange = { raw ->
                                            val snapped = raw.roundToInt().coerceIn(-1, 2)
                                            if (snapped != fontSizeStep) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectFontSizeStep(snapped)
                                            }
                                        },
                                        valueRange = -1f..2f,
                                        steps = 2,
                                        colors = SliderDefaults.colors(
                                            thumbColor = c.accent,
                                            activeTrackColor = c.accent,
                                            inactiveTrackColor = c.bgSoft
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        listOf("Small", "Default", "Large", "X-Large").forEach { lbl ->
                                            Text(text = lbl, fontSize = 11.sp, color = c.inkMuted)
                                        }
                                    }
                                }
                            }

                            var bodyFontExpanded by remember { mutableStateOf(false) }
                            var headwordFontExpanded by remember { mutableStateOf(false) }

                            Text(
                                text = "FONTS",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                // Collapsible App Font Picker
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            bodyFontExpanded = !bodyFontExpanded
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.bgSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FontDownload,
                                                contentDescription = null,
                                                tint = c.ink,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column {
                                            Text("App Font", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                            Text(fontOption.label, fontSize = 12.sp, color = c.inkMuted)
                                        }
                                    }
                                    Icon(
                                        imageVector = if (bodyFontExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = c.inkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = bodyFontExpanded,
                                    enter = fadeIn(FastMotion.fastTween(140)) + expandVertically(FastMotion.snappySpring()),
                                    exit = fadeOut(FastMotion.fastTween(100)) + shrinkVertically(FastMotion.fastTween(120))
                                ) {
                                    Column {
                                        AppFontOption.entries.forEach { opt ->
                                            val selected = fontOption == opt
                                            HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSelectFont(opt)
                                                    }
                                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = opt.label,
                                                    fontSize = 14.5.sp,
                                                    fontFamily = opt.toFontFamily(),
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                    color = c.ink
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = opt.sampleText,
                                                        fontSize = 13.sp,
                                                        fontFamily = opt.toFontFamily(),
                                                        color = c.inkMuted
                                                    )
                                                    if (selected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "Selected",
                                                            tint = c.accent,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))

                                // Collapsible Headword Serif Font Picker
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            headwordFontExpanded = !headwordFontExpanded
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.bgSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Aa",
                                                fontFamily = headwordFontOption.toFontFamily(),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = c.ink
                                            )
                                        }
                                        Column {
                                            Text("Headword Font (Serif)", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                            Text(headwordFontOption.label, fontSize = 12.sp, color = c.inkMuted)
                                        }
                                    }
                                    Icon(
                                        imageVector = if (headwordFontExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = c.inkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = headwordFontExpanded,
                                    enter = fadeIn(FastMotion.fastTween(140)) + expandVertically(FastMotion.snappySpring()),
                                    exit = fadeOut(FastMotion.fastTween(100)) + shrinkVertically(FastMotion.fastTween(120))
                                ) {
                                    Column {
                                        HeadwordFontOption.entries.forEach { opt ->
                                            val selected = headwordFontOption == opt
                                            HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSelectHeadwordFont(opt)
                                                    }
                                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = opt.label,
                                                    fontSize = 15.sp,
                                                    fontFamily = opt.toFontFamily(),
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                    color = c.ink
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = opt.sampleText,
                                                        fontSize = 13.5.sp,
                                                        fontFamily = opt.toFontFamily(),
                                                        color = c.inkMuted
                                                    )
                                                    if (selected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "Selected",
                                                            tint = c.accent,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCardGroup {
                                SettingsToggleRow(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = "Glow Effects",
                                    subtitle = "Soft ambient lighting on buttons & cards",
                                    checked = glowEnabled,
                                    onCheckedChange = onToggleGlow
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.AcUnit,
                                    title = "Snowfall Effects",
                                    subtitle = "Falling snow & swipeable snow drifts on any theme",
                                    checked = snowEnabled,
                                    onCheckedChange = onToggleSnow
                                )
                            }
                        }

                        SettingsSubPage.PREFERENCES -> {
                            Text(
                                text = "PRACTICE SESSION SIZE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Words per practice session",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(10 to "10", 15 to "15", 20 to "20", 30 to "30", 0 to "All").forEach { (sz, lbl) ->
                                            val picked = sessionSize == sz
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (picked) c.accent else c.bgSoft)
                                                    .border(1.dp, if (picked) c.accent else c.border, CircleShape)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSelectSessionSize(sz)
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = lbl,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (picked) c.accentInk else c.ink
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "DAILY XP GOAL",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Target XP per day",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(20, 50, 100, 150).forEach { goal ->
                                            val picked = dailyXpGoal == goal
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (picked) c.accent else c.bgSoft)
                                                    .border(1.dp, if (picked) c.accent else c.border, CircleShape)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onSelectDailyXpGoal(goal)
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$goal XP",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (picked) c.accentInk else c.ink
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "AUDIO",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                SettingsToggleRow(
                                    icon = Icons.Rounded.VolumeUp,
                                    title = "Sound Effects",
                                    subtitle = if (soundEffectsEnabled) "Play chime on correct & wrong answers" else "Muted during practice sessions",
                                    checked = soundEffectsEnabled,
                                    onCheckedChange = onToggleSoundEffects
                                )
                                var letterBoxesOn by remember { mutableStateOf(com.minevra.wordbook.data.WordbookStorage.isLetterBoxesEnabled(context)) }
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.Spellcheck,
                                    title = "Spelling Letter Boxes",
                                    subtitle = if (letterBoxesOn) "Show per-letter boxes with auto spaces & hyphens" else "Classic free-text input box",
                                    checked = letterBoxesOn,
                                    onCheckedChange = { next ->
                                        letterBoxesOn = next
                                        com.minevra.wordbook.data.WordbookStorage.setLetterBoxesEnabled(context, next)
                                    }
                                )
                            }

                            Text(
                                text = "DAILY REMINDER",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                SettingsToggleRow(
                                    icon = Icons.Rounded.NotificationsActive,
                                    title = "Study Reminder",
                                    subtitle = if (reminderSettings.enabled) "Daily at ${reminderSettings.formattedTime}" else "Off · Daily study reminder",
                                    checked = reminderSettings.enabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onUpdateReminder(reminderSettings.copy(enabled = enable))
                                        }
                                    }
                                )
                                if (reminderSettings.enabled) {
                                    HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Reminder time",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(9, 13, 18, 20, 22).forEach { hr ->
                                                val picked = reminderSettings.hour == hr
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(CircleShape)
                                                        .background(if (picked) c.accent else c.bgSoft)
                                                        .border(1.dp, if (picked) c.accent else c.border, CircleShape)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onUpdateReminder(reminderSettings.copy(hour = hr, minute = 0))
                                                        }
                                                        .padding(vertical = 7.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = String.format("%02d:00", hr),
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (picked) c.accentInk else c.ink
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSubPage.DATA -> {
                            val formattedCount = remember(wordCount) {
                                NumberFormat.getIntegerInstance().format(wordCount)
                            }
                            Text(
                                text = "WORDBOOK & DICTIONARY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                SettingsInfoRow("Saved Entries", savedEntriesCount.toString())
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Label,
                                    title = "Tags",
                                    trailingText = "${tags.size} ${if (tags.size == 1) "tag" else "tags"}",
                                    onClick = { subPage = SettingsSubPage.TAGS }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsInfoRow(
                                    "Offline Dictionary",
                                    "$formattedCount (${if (isFullDict) "Full" else "Core"})"
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Refresh,
                                    title = "Refresh Offline Dictionary",
                                    onClick = onRedownloadDict
                                )
                            }

                            Text(
                                text = "BACKUPS & TRANSFER",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsCardGroup {
                                SettingsRowItem(
                                    icon = Icons.Rounded.History,
                                    title = "Wordbook Versions & Backups",
                                    trailingText = "${snapshots.size}/5",
                                    onClick = { subPage = SettingsSubPage.VERSIONS }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Upload,
                                    title = "Import & Recent Uploads",
                                    onClick = onOpenImportCenter
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Download,
                                    title = "Export Backup (JSON)",
                                    onClick = onExportBackup
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Description,
                                    title = "Export Markdown (.md)",
                                    onClick = onExportMarkdown
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Delete,
                                    title = "Trash Bin",
                                    trailingText = if (trashEntries.isEmpty()) "Empty" else "${trashEntries.size} items",
                                    onClick = { subPage = SettingsSubPage.TRASH }
                                )
                            }
                        }

                        SettingsSubPage.TAGS -> {
                            Text(
                                text = "Organize your words with tags. Tap a tag to open it in Wordbook, or edit and delete custom tags below.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            PrimaryPillButton(
                                text = "+ Create New Tag",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    editingSettingsTag = null
                                    showSettingsTagDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "ALL TAGS (${tags.size})",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            if (tags.isEmpty()) {
                                SettingsCardGroup {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 26.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No tags yet.",
                                            fontSize = 14.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                }
                            } else {
                                SettingsCardGroup {
                                    tags.forEachIndexed { idx, tag ->
                                        val tagWordCount = remember(currentEntries, tag.id) {
                                            currentEntries.count { tag.id in it.tagIds }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSelectTagFilter(tag.id)
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(c.bgSoft),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Label,
                                                        contentDescription = null,
                                                        tint = c.ink,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "#${tag.name}",
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = c.ink
                                                        )
                                                        if (tag.builtin) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(CircleShape)
                                                                    .background(c.bgSoft)
                                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "default",
                                                                    fontFamily = FontFamily.Monospace,
                                                                    fontSize = 9.5.sp,
                                                                    color = c.inkMuted
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "$tagWordCount ${if (tagWordCount == 1) "word" else "words"}",
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 11.sp,
                                                        color = c.inkMuted
                                                    )
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                SmallIconButton(
                                                    icon = Icons.Rounded.Edit,
                                                    contentDescription = "Rename tag",
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        editingSettingsTag = tag
                                                        showSettingsTagDialog = true
                                                    }
                                                )
                                                if (!tag.builtin) {
                                                    SmallIconButton(
                                                        icon = Icons.Rounded.Delete,
                                                        contentDescription = "Delete tag",
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onDeleteTag(tag.id)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        if (idx < tags.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSubPage.VERSIONS -> {
                            Text(
                                text = "Automatic daily backups are created on your first launch each day (up to 5 saved). Tap any version to preview what will be added or removed.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            SettingsCardGroup {
                                SettingsInfoRow("Wordbook Format", "v$wordbookSchemaVersion")
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = "Check Word Improvements & Duplicates",
                                    onClick = {
                                        onDismiss()
                                        onOpenWordbookUpgrade()
                                    }
                                )
                            }

                            PrimaryPillButton(
                                text = "Save Backup Snapshot Now",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCreateManualSnapshot()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "SAVED VERSIONS (${snapshots.size}/5)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            if (snapshots.isEmpty()) {
                                SettingsCardGroup {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 26.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No snapshots saved yet.",
                                            fontSize = 14.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                }
                            } else {
                                SettingsCardGroup {
                                    snapshots.forEachIndexed { idx, snap ->
                                        val stamp = remember(snap.createdAt) {
                                            SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(snap.createdAt))
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    previewingSnapshot = snap
                                                }
                                                .padding(horizontal = 16.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = snap.label,
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink
                                                )
                                                Text(
                                                    text = "$stamp · ${snap.entries.size} words · ${snap.tags.size} tags",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 11.sp,
                                                    color = c.inkMuted
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                SmallIconButton(
                                                    icon = Icons.Rounded.Delete,
                                                    contentDescription = "Delete snapshot",
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onDeleteSnapshot(snap.id)
                                                    }
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ChevronRight,
                                                    contentDescription = "Compare",
                                                    tint = c.inkMuted,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        if (idx < snapshots.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSubPage.TRASH -> {
                            Text(
                                text = "Deleted words stay here for 30 days before permanent removal.",
                                fontSize = 13.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            if (trashEntries.isEmpty()) {
                                SettingsCardGroup {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Trash Bin is empty",
                                            fontSize = 14.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                }
                            } else {
                                SecondaryPillButton(
                                    text = "Empty Trash (${trashEntries.size})",
                                    icon = Icons.Rounded.DeleteForever,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onEmptyTrash()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsCardGroup {
                                    trashEntries.forEachIndexed { idx, item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = item.entry.displayHeadword,
                                                    fontFamily = FontFamily.Serif,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink
                                                )
                                                Text(
                                                    text = "${item.daysRemaining}d left",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 11.sp,
                                                    color = c.inkMuted
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                SmallIconButton(
                                                    icon = Icons.Rounded.RestoreFromTrash,
                                                    contentDescription = "Restore",
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onRestoreTrashEntry(item.entry.id)
                                                    }
                                                )
                                                SmallIconButton(
                                                    icon = Icons.Rounded.DeleteForever,
                                                    contentDescription = "Delete permanently",
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onDeleteTrashForever(item.entry.id)
                                                    }
                                                )
                                            }
                                        }
                                        if (idx < trashEntries.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSubPage.SUPPORT -> {
                            Text(
                                text = "REPORT A BUG OR ASK FOR A FEATURE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            SettingsCardGroup {
                                SettingsRowItem(
                                    icon = Icons.Rounded.PersonAdd,
                                    title = "Share with a friend",
                                    onClick = {
                                        val shareText = "Check out Minevra Wordbook — a free, ad-free offline English vocabulary notebook by CoderMing: ${AppMetadata.GITHUB_REPO_URL}"
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share Minevra Wordbook"))
                                    }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Star,
                                    title = "View source & give a star",
                                    onClick = { openUrl(context, AppMetadata.GITHUB_REPO_URL) }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Coffee,
                                    title = "Buy me a coffee (Donate)",
                                    onClick = {
                                        onShowToast("Donate link coming soon — opening CoderMing")
                                        openUrl(context, AppMetadata.WEBSITE_URL)
                                    }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.BugReport,
                                    title = "Report an issue",
                                    onClick = { openUrl(context, AppMetadata.GITHUB_ISSUES_URL) }
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(c.bgSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Coffee,
                                        contentDescription = null,
                                        tint = c.ink,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = "Thanks for being here",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink
                                )
                                Text(
                                    text = "Minevra Wordbook is free, open-source, and always will be — with no ads and nothing hidden.",
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = c.inkSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "If it helps you grow your English vocabulary, a star on GitHub makes my day.",
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = c.inkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        SettingsSubPage.ABOUT -> {
                            SettingsCardGroup {
                                SettingsInfoRow("App Name", AppMetadata.APP_FULL_NAME)
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsInfoRow("Developer", AppMetadata.DEVELOPER)
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsInfoRow("Version", AppMetadata.CURRENT_VERSION)
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsInfoRow("License", "Open Source (FOSS)")
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(c.bgElevated)
                                    .border(1.dp, c.border, RoundedCornerShape(18.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ABOUT",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.5.sp,
                                    color = c.inkMuted
                                )
                                Text(
                                    text = "Minevra Wordbook is a fast, native, offline-first English vocabulary notebook developed by CoderMing. Designed for learners who want clean organization, word forms, Markdown sync, and distraction-free study.",
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = c.inkSecondary
                                )
                            }

                            SettingsCardGroup {
                                SettingsRowItem(
                                    icon = Icons.Rounded.Language,
                                    title = "Website",
                                    trailingText = "coderming.com",
                                    onClick = { openUrl(context, AppMetadata.WEBSITE_URL) }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.Code,
                                    title = "Open Source Repository",
                                    trailingText = "GitHub",
                                    onClick = { openUrl(context, AppMetadata.GITHUB_REPO_URL) }
                                )
                                HorizontalDivider(thickness = 1.dp, color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
                                SettingsRowItem(
                                    icon = Icons.Rounded.History,
                                    title = "Update Logs",
                                    trailingText = "All versions",
                                    onClick = { subPage = SettingsSubPage.CHANGELOG }
                                )
                            }
                        }

                        SettingsSubPage.CHANGELOG -> {
                            AppMetadata.CHANGELOG.forEach { log ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(c.bgElevated)
                                        .border(1.dp, c.border, RoundedCornerShape(18.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "v${log.version}",
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink
                                        )
                                        Text(
                                            text = log.date,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                    HorizontalDivider(thickness = 1.dp, color = c.border)
                                    log.highlights.forEach { line ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "•",
                                                color = c.inkMuted,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = line,
                                                fontSize = 13.5.sp,
                                                lineHeight = 19.5.sp,
                                                color = c.inkSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }

            ProfileSetupOverlay(
                visible = showEditProfile,
                initialProfile = userProfile,
                isFirstLaunch = false,
                onSave = { updated ->
                    onUpdateProfile(updated)
                    showEditProfile = false
                    onShowToast("Profile updated")
                },
                onDismiss = { showEditProfile = false }
            )

            val snapToPreview = previewingSnapshot
            if (snapToPreview != null) {
                SnapshotDiffRestoreScreen(
                    snapshot = snapToPreview,
                    currentEntries = currentEntries,
                    onConfirmRestore = { chosen ->
                        onRestoreSnapshot(chosen)
                        previewingSnapshot = null
                    },
                    onBack = { previewingSnapshot = null }
                )
            }

            TagModalDialog(
                visible = showSettingsTagDialog,
                editingTag = editingSettingsTag,
                onDismiss = { showSettingsTagDialog = false },
                onConfirm = { newName ->
                    val current = editingSettingsTag
                    if (current != null) {
                        onRenameTag(current.id, newName)
                    } else {
                        onCreateTag(newName)
                    }
                    showSettingsTagDialog = false
                },
                onDelete = { tagId ->
                    onDeleteTag(tagId)
                    showSettingsTagDialog = false
                }
            )
        }
    }
}

@Composable
private fun SettingsCardGroup(content: @Composable () -> Unit) {
    val c = LocalWordbookColors.current
    SnowCapSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        maxSnowHeight = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ambientGlow(c.glowSubtle, cornerRadius = 18.dp, blurRadius = 10.dp, offsetY = 2.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(c.bgElevated)
                .border(1.dp, c.border, RoundedCornerShape(18.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.bgSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = c.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = c.ink
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = c.inkMuted
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = c.inkMuted,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.bgSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = c.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = c.inkMuted
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.accentInk,
                checkedTrackColor = c.accent,
                uncheckedThumbColor = c.inkMuted,
                uncheckedTrackColor = c.bgSoft,
                uncheckedBorderColor = c.borderStrong
            )
        )
    }
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.5.sp, color = c.ink)
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            color = c.inkSecondary
        )
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}
