package com.happyappstudio.vntax.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.monetization.NativeAdMedium
import com.happyappstudio.vntax.core.monetization.NativeAdSmall
import com.happyappstudio.vntax.ui.components.*

@Composable
fun HomeScreen(
    onNavigatePremium: () -> Unit = {},
    onNavigateSalary: () -> Unit = {},
    onNavigateBusinessMonthly: () -> Unit = {},
    onNavigateBusinessQuarter: () -> Unit = {},
    onNavigateBusinessYear: () -> Unit = {},
    onNavigateSettlement: () -> Unit = {},
    onNavigateDisclaimer: () -> Unit = {}
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // ================= HEADER =================

            HeaderSection(
                onUpgradeClick = onNavigatePremium,
                onDisclaimerClick = onNavigateDisclaimer
            )

            // ================= CONTENT =================

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {

                HomeSection(title = "Thuế Thu Nhập Cá Nhân") {

                    HomeCard(
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                        title = "TNCN Theo Tháng",
                        description = "Tính thuế thu nhập theo từng tháng",
                        onClick = onNavigateSalary
                    )

                    HomeCard(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = "Quyết Toán Năm",
                        description = "Tổng hợp và quyết toán thuế cả năm",
                        onClick = onNavigateSettlement
                    )
                }

                //====== NATIVE ADS ===
                Spacer(Modifier.height(16.dp))
                NativeAdSmall()

                //======= CÁ NHÂN / HỘ KINH DOANH ========
                Spacer(Modifier.height(32.dp))

                HomeSection(title = "Cá Nhân Kinh Doanh / Hộ Kinh Doanh") {

                    HomeCard(
                        icon = Icons.Outlined.CalendarMonth,
                        title = "Theo Tháng",
                        description = "Tính thuế kinh doanh - nộp theo tháng",
                        onClick = onNavigateBusinessMonthly
                    )

                    HomeCard(
                        icon = Icons.Outlined.DateRange,
                        title = "Theo Quý",
                        description = "Tính thuế kinh doanh - nộp theo quý",
                        onClick = onNavigateBusinessQuarter
                    )

                    HomeCard(
                        icon = Icons.Outlined.Analytics,
                        title = "Tổng Hợp Năm",
                        description = "Báo cáo và tổng hợp thuế cả năm",
                        onClick = onNavigateBusinessYear
                    )
                }
                //====== NATIVE ADS ===
                Spacer(Modifier.height(16.dp))
                NativeAdMedium()
                Spacer(Modifier.height(60.dp))
            }
        }
    }
}

@Composable
fun HeaderSection(
    onUpgradeClick: () -> Unit,
    onDisclaimerClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 24.dp,
                    bottomEnd = 28.dp
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 32.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Tính Thuế Việt Nam",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Công cụ ước tính thuế nhanh & chính xác",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                DisclaimerLink(
                    onClick = onDisclaimerClick
                )
            }

            // ===== PREMIUM ICON =====

            IconButton(
                onClick = onUpgradeClick
            ) {

                Icon(
                    Icons.Outlined.WorkspacePremium,
                    contentDescription = "Upgrade Premium",
                    tint = Color.White
                )

            }

        }

    }

}

@Composable
fun HomeSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Column {

        Text(
            text = title.uppercase(),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
fun HomeCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // glow icon background
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}