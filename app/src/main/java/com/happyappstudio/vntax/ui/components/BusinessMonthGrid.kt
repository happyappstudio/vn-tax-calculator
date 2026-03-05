package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.business.BusinessMonthUiModel

@Composable
fun BusinessMonthGrid(
    items: List<BusinessMonthUiModel>,
    showExpense: Boolean,
    onClick: (BusinessMonthUiModel) -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        items.chunked(3).forEach { rowItems ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                rowItems.forEach { item ->

                    val background = MaterialTheme.colorScheme.surface

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onClick(item) },
                        colors = CardDefaults.cardColors(
                            containerColor = background
                        ),
                        border = BorderStroke(
                            2.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Tháng ${item.month}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            // DOANH THU
                            Text(
                                text = MoneyFormatter.format(item.revenue),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Medium
                            )

                            if (showExpense) {

                                // CHI PHÍ
                                Text(
                                    text = MoneyFormatter.format(item.expense),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFC62828),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // nếu row cuối < 3 item thì fill spacer
                if (rowItems.size < 3) {
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}