package com.filo.capsule

import android.os.Build
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun CapsuleIsland() {
    val ctx = LocalContext.current
    val scheme = if (Build.VERSION.SDK_INT >= 31) dynamicDarkColorScheme(ctx) else darkColorScheme()
    val nav = CapsuleState.nav
    val timer = CapsuleState.timer
    val media = CapsuleState.media
    var expanded by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = scheme) {
        if (nav != null || timer != null || media != null) {
            val isMedia = nav == null && timer == null
            val (icon, title, sub) = when {
                nav != null -> Triple(Icons.Rounded.Navigation, nav.title, nav.text)
                timer != null -> Triple(
                    Icons.Rounded.Timer,
                    timer.title.ifBlank { "Timer" },
                    timer.text
                )
                else -> Triple(
                    Icons.Rounded.MusicNote,
                    media?.title.orEmpty(),
                    media?.artist.orEmpty()
                )
            }

            val width by animateDpAsState(
                if (expanded) 330.dp else 160.dp,
                spring(0.5f, Spring.StiffnessLow),
                label = "width"
            )
            val radius by animateDpAsState(
                if (expanded) 32.dp else 24.dp,
                spring(0.6f, Spring.StiffnessMedium),
                label = "radius"
            )

            Box(
                Modifier
                    .width(width)
                    .animateContentSize(spring(0.5f, Spring.StiffnessLow))
                    .clip(RoundedCornerShape(radius))
                    .background(Color.Black)
                    .clickable { expanded = !expanded }
            ) {
                if (expanded) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val art = if (isMedia) media?.art else null
                            if (art != null) {
                                Image(
                                    bitmap = art.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                                )
                            } else {
                                Icon(
                                    icon, null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    title, color = Color.White, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    sub, color = Color.White.copy(alpha = 0.6f), maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        if (isMedia) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(onClick = {
                                    CapsuleState.controller?.transportControls?.skipToPrevious()
                                }) {
                                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White)
                                }
                                IconButton(onClick = {
                                    val t = CapsuleState.controller?.transportControls
                                    if (media?.playing == true) t?.pause() else t?.play()
                                }) {
                                    Icon(
                                        if (media?.playing == true) Icons.Rounded.Pause
                                        else Icons.Rounded.PlayArrow,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    CapsuleState.controller?.transportControls?.skipToNext()
                                }) {
                                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            title.ifBlank { sub }, color = Color.White, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
