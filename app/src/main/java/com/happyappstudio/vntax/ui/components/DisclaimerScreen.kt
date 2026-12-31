package com.happyappstudio.vntax.ui.components

import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.sp

private val OFFICIAL_SITES_VI = listOf(
    LegalSource("Cục Thuế (Bộ Tài chính)", "https://www.gdt.gov.vn"),
    LegalSource("Cổng Thông tin điện tử Chính phủ", "https://chinhphu.vn")
)

private val OFFICIAL_SITES_EN = listOf(
    LegalSource("Department of Taxation (Ministry of Finance)", "https://www.gdt.gov.vn"),
    LegalSource("Vietnam Government Portal", "https://chinhphu.vn")
)

@Composable
fun DisclaimerScreen(
    onBack: () -> Unit
) {

    var isEnglish by rememberSaveable { mutableStateOf(false) }

    AppScreenScaffold(
        title = if (isEnglish) "Disclaimer & sources" else "Thông tin & nguồn luật",
        onBack = onBack
    ) { padding ->

        ScreenColumn(padding) {

            SegmentedChoice(
                options = listOf(false to "Tiếng Việt", true to "English"),
                selected = isEnglish,
                onSelect = { isEnglish = it }
            )

            SectionCard(if (isEnglish) "Disclaimer" else "Tuyên bố miễn trừ trách nhiệm") {
                Text(
                    if (isEnglish)
                        "This application is not affiliated with, endorsed by, or representing the Government of " +
                                "Vietnam or the Department of Taxation.\n\n" +
                                "The tax calculations are for reference only and may not reflect the latest " +
                                "regulations. Tax rules last reviewed: ${LegalSources.REVIEWED_ON}.\n\n" +
                                "Please verify tax information with official sources or the tax authorities " +
                                "when necessary."
                    else
                        "Ứng dụng này không liên kết, không đại diện và không được xác nhận bởi Chính phủ " +
                                "Việt Nam hoặc Cục Thuế.\n\n" +
                                "Kết quả tính thuế chỉ để tham khảo và có thể chưa phản ánh đầy đủ quy định mới " +
                                "nhất. Mức thuế được rà soát gần nhất ngày ${LegalSources.REVIEWED_ON}.\n\n" +
                                "Hãy kiểm tra lại tại nguồn chính thức hoặc hỏi cơ quan thuế khi cần.",
                    fontSize = TextSize.Body,
                    lineHeight = 24.sp
                )
            }

            SectionCard(if (isEnglish) "Official sources" else "Nguồn chính thức") {
                LegalLinks(if (isEnglish) OFFICIAL_SITES_EN else OFFICIAL_SITES_VI)
            }

            SectionCard(if (isEnglish) "Legal documents (Vietnamese)" else "Văn bản pháp luật app áp dụng") {
                LegalLinks(LegalSources.ALL)
            }
        }
    }
}
