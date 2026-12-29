package com.mediasieve.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.model.MediaType
import com.mediasieve.app.ui.theme.AmberAccent
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.raylineHairlineColor
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaGridTile(
    item: MediaItem,
    isSelected: Boolean,
    selectionMode: Boolean,
    discreetMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val bucketColor = Color(item.smartBucket.colorHex)
    val restBorder = raylineHairlineColor()

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RaylineRadius.card)
            .background(Color(0xFF0E1014))
            .border(
                width = if (isSelected) 2.25.dp else 0.75.dp,
                color = if (isSelected) colors.primary else restBorder,
                shape = RaylineRadius.card
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(File(item.path))
                .size(360)
                .apply {
                    if (item.isVideo) {
                        videoFrameMillis(1000L)
                    }
                }
                .crossfade(true)
                .build(),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(if (discreetMode) Modifier.blur(26.dp) else Modifier)
        )

        // Centered subtle play disc for video items (clean cinema cue)
        if (item.mediaType == MediaType.VIDEO && !discreetMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0x990D0E12))
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "视频",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Anti-embarrassment opaque frosted privacy cover (protects API 26-30 as well)
        if (discreetMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.surfaceVariant.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface.copy(alpha = 0.85f))
                        .border(0.75.dp, restBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "隐私遮罩",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Quiet bottom gradient scrim for crisp legibility over bright or dark artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xD90A0B0F))
                    )
                )
                .padding(horizontal = RaylineSpace.s1_5, vertical = 5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(bucketColor)
                    )
                    Text(
                        text = item.smartBucket.shortName,
                        color = Color(0xFFF3F4F6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (item.mediaType) {
                    MediaType.VIDEO -> {
                        Text(
                            text = item.formattedDuration.ifEmpty { "视频" },
                            color = Color(0xFFF3F4F6),
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RaylineRadius.chip)
                                .background(Color(0xBF0E1014))
                                .border(0.5.dp, Color.White.copy(alpha = 0.14f), RaylineRadius.chip)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }

                    MediaType.ANIMATED_IMAGE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RaylineRadius.chip)
                                .background(Color(0xCC0E1014))
                                .border(0.5.dp, Color.White.copy(alpha = 0.14f), RaylineRadius.chip)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(AmberAccent)
                            )
                            Text(
                                text = "GIF",
                                color = Color(0xFFFDE68A),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    MediaType.IMAGE -> {
                        Text(
                            text = item.formattedSize,
                            color = Color(0xFFD1D5DB),
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Top-left restrained AI / Visual indicator badge
        if (item.aiSignals != null) {
            val tint = if (item.aiSignals.hasSensitiveHint) RoseDanger else Color(0xFF7DD3FC)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0E1014))
                    .border(0.5.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI 已扫描",
                    tint = tint,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        // Top-right selection circle
        if (selectionMode || isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else Color(0x990E1014))
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) colors.primary else Color.White.copy(alpha = 0.85f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "已选中",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
