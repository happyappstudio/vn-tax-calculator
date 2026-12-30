package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DisclaimerLink(
    onClick: () -> Unit
) {

    Text(
        text = "Disclaimer • Data Sources",
        modifier = Modifier
            .clickable { onClick() },
        textAlign = TextAlign.Left,
        fontSize = 12.sp,
        color = Color.White
    )
}
@Composable
fun DisclaimerScreen(
    onBack: () -> Unit
) {

    var isEnglish by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {

        // ===== HEADER =====

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
            }

            Spacer(Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (isEnglish) "EN" else "VI",
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.width(8.dp))

                Switch(
                    checked = isEnglish,
                    onCheckedChange = { isEnglish = it }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ===== TITLE =====

        Text(
            text = if (isEnglish) "Disclaimer" else "Tuyên Bố Miễn Trừ Trách Nhiệm",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        // ===== CONTENT =====

        Text(
            text = if (isEnglish) {

                """
This application is not affiliated with, endorsed by, or representing 
the Government of Vietnam or the Department of Taxation.

The tax calculations provided by this app are for reference purposes only 
and may not reflect the latest regulations.
Tax rules last reviewed: ${LegalSources.REVIEWED_ON}.

Users should verify tax information from official government sources 
or consult tax authorities when necessary.
                """.trimIndent()

            } else {

                """
Ứng dụng này không liên kết, không đại diện và không được xác nhận 
bởi Chính phủ Việt Nam hoặc Cục Thuế.

Các kết quả tính thuế trong ứng dụng chỉ mang tính tham khảo 
và có thể chưa phản ánh đầy đủ các quy định mới nhất.
Mức thuế được rà soát gần nhất ngày ${LegalSources.REVIEWED_ON}.

Người dùng nên kiểm tra thông tin tại các nguồn chính thức 
hoặc liên hệ cơ quan thuế khi cần thiết.
                """.trimIndent()

            }
        )

        Spacer(Modifier.height(28.dp))

        // ===== SOURCES =====

        Text(
            text = if (isEnglish) "Official Sources" else "Nguồn Thông Tin Chính Thức",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (isEnglish)
                "Department of Taxation (Ministry of Finance)"
            else
                "Cục Thuế (Bộ Tài chính)"
        )

        Text(
            text = "https://www.gdt.gov.vn",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://www.gdt.gov.vn")
            }
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (isEnglish)
                "Vietnam Government Portal"
            else
                "Cổng Thông Tin Chính Phủ"
        )

        Text(
            text = "https://chinhphu.vn",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://chinhphu.vn")
            }
        )

        Spacer(Modifier.height(12.dp))

        LegalLinks(LegalSources.ALL)

        Spacer(Modifier.height(40.dp))
    }
}