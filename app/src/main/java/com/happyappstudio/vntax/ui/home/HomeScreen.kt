package com.happyappstudio.vntax.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onNavigateBusinessQuick: () -> Unit = {},
    onNavigateBusinessLedger: () -> Unit = {},
    onNavigateSettlement: () -> Unit = {},
    onNavigateDisclaimer: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {

        HomeHeader(onUpgradeClick = onNavigatePremium)

        Column(
            modifier = Modifier
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            HomeSectionTitle("Tôi làm công ăn lương")

            HomeCard(
                icon = Icons.Outlined.Payments,
                title = "Thuế lương hằng tháng",
                description = "Lương gross trừ gì, thực nhận bao nhiêu",
                onClick = onNavigateSalary
            )

            HomeCard(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                title = "Quyết toán thuế năm",
                description = "Được hoàn hay phải nộp thêm thuế",
                onClick = onNavigateSettlement
            )

            Spacer(Modifier.height(8.dp))

            HomeSectionTitle("Tôi kinh doanh, cho thuê nhà")

            HomeCard(
                icon = Icons.Outlined.Calculate,
                title = "Tính nhanh thuế kinh doanh",
                description = "Nhập một con số doanh thu, biết ngay thuế cả năm",
                onClick = onNavigateBusinessQuick
            )

            HomeCard(
                icon = Icons.Outlined.CalendarMonth,
                title = "Sổ doanh thu & tờ khai",
                description = "Ghi doanh thu từng tháng, xem số thuế và hạn nộp từng quý",
                onClick = onNavigateBusinessLedger
            )

            NativeAdSmall()

            SectionCard("Quy định cần nhớ năm 2026 và 2027") {
                BreakdownRow(
                    "Miễn thuế cho hộ kinh doanh", "đến 1 tỷ/năm",
                    "Trên mức này: thuế GTGT tính trên toàn bộ doanh thu, thuế TNCN chỉ tính phần vượt"
                )
                BreakdownRow(
                    "Giảm thuế TNCN cho hộ kinh doanh", "30%",
                    "Doanh thu đến 10 tỷ/năm, không giảm thuế GTGT"
                )
                BreakdownRow(
                    "Giảm trừ cho người làm công", "15,5 triệu/tháng",
                    "Thêm 6,2 triệu cho mỗi người phụ thuộc"
                )
            }

            AppOutlinedButton(
                text = "Thông tin & nguồn luật",
                icon = Icons.Outlined.Gavel,
                onClick = onNavigateDisclaimer
            )

            Hint(
                "Kết quả chỉ để tham khảo. App không đại diện cho cơ quan nhà nước. " +
                        "Mức thuế rà soát ngày ${LegalSources.REVIEWED_ON}."
            )

            NativeAdMedium()
        }
    }
}

@Composable
private fun HomeHeader(onUpgradeClick: () -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 24.dp),
        verticalAlignment = Alignment.Top
    ) {

        Column(Modifier.weight(1f)) {
            Text(
                "Tính Thuế Việt Nam",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "Bạn muốn tính thuế nào?",
                fontSize = 15.sp,
                color = Color.White
            )
        }

        IconButton(onClick = onUpgradeClick) {
            Icon(
                Icons.Outlined.WorkspacePremium,
                contentDescription = "Bỏ quảng cáo",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun HomeSectionTitle(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun HomeCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }

        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Hint(description)
        }

        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
