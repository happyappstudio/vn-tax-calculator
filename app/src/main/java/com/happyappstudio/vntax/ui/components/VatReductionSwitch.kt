package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun VatReductionSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            FieldLabel("Hàng của tôi đang được giảm VAT (10% còn 8%)")
            Hint(
                "Khi đó tỷ lệ thuế GTGT của hộ kinh doanh giảm 20%, chỉ đến hết 31/12/2026. " +
                        "Không áp dụng cho viễn thông, tài chính, bất động sản, hàng chịu thuế tiêu thụ đặc biệt..."
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
