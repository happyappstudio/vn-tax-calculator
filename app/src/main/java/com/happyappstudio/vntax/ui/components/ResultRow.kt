package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path


@Composable
fun ResultRow(
    label: String,
    value: String,
    bold: Boolean = false,
    highlight: Boolean = false,
    showDivider: Boolean = false,
    info: String? = null,
    modifier: Modifier = Modifier
) {

    var showTooltip by remember { mutableStateOf(false) }

    var iconPosition by remember { mutableStateOf(IntOffset.Zero) }

    Column(modifier = modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (info != null) {

                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { showTooltip = true }
                            .onGloballyPositioned { coords ->

                                val bounds = coords.boundsInWindow()

                                iconPosition = IntOffset(
                                    bounds.left.toInt(),
                                    bounds.top.toInt()+24
                                )
                            }
                    )
                }

                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
                color =
                    if (highlight)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            )
        }

        if (showDivider) {

            Spacer(Modifier.height(8.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }

    // ===== TOOLTIP =====

    if (showTooltip) {

        Popup(
            popupPositionProvider = object : PopupPositionProvider {

                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize
                ): IntOffset {

                    return iconPosition
                }
            },
            onDismissRequest = { showTooltip = false }
        ) {

            Box {

                Column {

                    // ===== ARROW =====
                    Canvas(
                        modifier = Modifier
                            .size(width = 16.dp, height = 8.dp)
                            .padding(start = 8.dp)
                    ) {

                        val path = Path()

                        path.moveTo(size.width / 2f, 0f)
                        path.lineTo(0f, size.height)
                        path.lineTo(size.width, size.height)
                        path.close()

                        drawPath(
                            path = path,
                            color = Color.Black
                        )
                    }

                    // ===== TOOLTIP =====
                    Box(
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(6.dp))
                            .background(Color.Black, RoundedCornerShape(6.dp))
                            .widthIn(max = 240.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {

                        Text(
                            text = info ?: "",
                            color = Color.White,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}