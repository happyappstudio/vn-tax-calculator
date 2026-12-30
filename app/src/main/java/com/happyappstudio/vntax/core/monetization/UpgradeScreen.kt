package com.happyappstudio.vntax.core.monetization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.happyappstudio.vntax.ui.components.*

@Composable
fun UpgradeScreen(
    onBuyClick: () -> Unit,
    onBack: () -> Unit
) {

    val isPremium by PremiumState.isPremium.collectAsState()

    AppScreenScaffold(title = "Bỏ quảng cáo", onBack = onBack) { padding ->

        ScreenColumn(padding) {

            if (isPremium) {

                NoticeCard("Bạn đã mua gói bỏ quảng cáo. Cảm ơn bạn đã ủng hộ ứng dụng.")

            } else {

                SectionCard("Dùng app không có quảng cáo", "Mua một lần, dùng mãi mãi") {
                    BreakdownRow("Bỏ toàn bộ quảng cáo", "✓")
                    BreakdownRow("Không phải gia hạn hằng tháng", "✓")
                    BreakdownRow("Đổi máy vẫn giữ, nếu dùng cùng tài khoản Google Play", "✓")
                }

                AppButton(text = "Mua gói bỏ quảng cáo", onClick = onBuyClick)

                Hint(
                    "Google Play hiện giá trước khi bạn xác nhận thanh toán. " +
                            "Mọi tính năng tính thuế đều miễn phí, dù bạn có mua hay không."
                )
            }
        }
    }
}
