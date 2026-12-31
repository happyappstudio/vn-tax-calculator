package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.heightIn
import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LegalSource(val title: String, val url: String)

object LegalSources {

    /** Ngày rà soát gần nhất của các mức thuế trong app. */
    const val REVIEWED_ON = "30/12/2026"

    val PERSONAL_INCOME_TAX_LAW = LegalSource(
        "Luật Thuế TNCN (Văn bản hợp nhất 192/2026)",
        "https://datafiles.chinhphu.vn/cpp/files/vbpq/2026/12/192-vbhn-vpqh.signed.pdf"
    )

    private val DECREE_253 = LegalSource(
        "Nghị định 253/2026/NĐ-CP hướng dẫn Luật Thuế TNCN",
        "https://xaydungchinhsach.chinhphu.vn/nghi-dinh-253-2026-nd-cp-huong-dan-thi-hanh-luat-thue-thu-nhap-ca-nhan-119260713171348107.htm"
    )

    private val DECREE_141 = LegalSource(
        "Nghị định 141/2026/NĐ-CP: ngưỡng doanh thu 1 tỷ đồng",
        "https://xaydungchinhsach.chinhphu.vn/toan-van-nghi-dinh-so-141-2026-nd-cp-nang-nguong-doanh-thu-khong-phai-chiu-thue-len-1-ty-dong-119260504154326455.htm"
    )

    private val DECREE_117 = LegalSource(
        "Nghị định 117/2025/NĐ-CP: kinh doanh trên sàn thương mại điện tử",
        "https://datafiles.chinhphu.vn/cpp/files/vbpq/2025/6/117-ndcp.signed.pdf"
    )

    val SALARY = listOf(PERSONAL_INCOME_TAX_LAW, DECREE_253)
    val BUSINESS = listOf(PERSONAL_INCOME_TAX_LAW, DECREE_141, DECREE_117)
    val ALL = (SALARY + BUSINESS).distinct()
}

@Composable
fun LegalLinks(sources: List<LegalSource>) {

    val uriHandler = LocalUriHandler.current

    sources.forEach { source ->
        Text(
            text = source.title,
            color = MaterialTheme.colorScheme.primary,
            fontSize = TextSize.Body,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { uriHandler.openUri(source.url) }
                .heightIn(min = 48.dp)
                .wrapContentHeight()
        )
    }
}
