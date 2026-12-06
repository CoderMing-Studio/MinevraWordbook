package com.minevra.wordbook.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.AppMetadata
import com.minevra.wordbook.data.AppUpdateInfo

@Composable
fun UpdateAvailableDialog(
    updateInfo: AppUpdateInfo?,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current

    UpdateModalShell(visible = updateInfo != null, onDismiss = onDismiss) {
        val info = updateInfo ?: return@UpdateModalShell
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(c.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = c.accentInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "Update Available",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "v${AppMetadata.CURRENT_VERSION} -> v${info.latestVersion}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = c.border)
        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = info.releaseNotes,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = c.inkSecondary
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("Later", color = c.inkSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(6.dp))
            PrimaryPillButton(
                text = "Download APK",
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.directApkUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                    }
                    onDismiss()
                },
                verticalPadding = 10.dp,
                horizontalPadding = 18.dp
            )
        }
    }
}

@Composable
fun WhatsNewDialog(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val latest = AppMetadata.CHANGELOG.firstOrNull() ?: return

    UpdateModalShell(visible = visible, onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(c.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = c.accentInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "What's New in v${latest.version}",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = latest.date,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = c.border)
        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            latest.highlights.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "•", color = c.inkMuted, fontSize = 14.sp)
                    Text(
                        text = item,
                        fontSize = 13.5.sp,
                        lineHeight = 19.5.sp,
                        color = c.inkSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(
            text = "Awesome",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            verticalPadding = 11.dp
        )
    }
}

@Composable
private fun UpdateModalShell(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = LocalWordbookColors.current
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)),
            exit = fadeOut(FastMotion.fastTween(90))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = FastMotion.snappySpring()
            ),
            exit = fadeOut(FastMotion.fastTween(90)) + scaleOut(
                targetScale = 0.95f,
                animationSpec = FastMotion.fastTween(90)
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.bgElevated)
                    .border(1.dp, c.border, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                content()
            }
        }
    }
}
