package com.happyappstudio.vntax.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.business.BusinessQuarterUiModel
import com.happyappstudio.vntax.ui.settlement.MonthUiModel

@Composable
fun QuarterGrid(
    quarters: List<BusinessQuarterUiModel>,
    onQuarterClick: (Int) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        quarters.chunked(2).forEach { row ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                row.forEach { q ->

                    QuarterItem(
                        model = q,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onQuarterClick(q.quarter)
                        }
                    )
                }

                if (row.size < 2) {

                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun QuarterItem(
    model: BusinessQuarterUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier.clickable { onClick() }
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                "Quý ${model.quarter}",
                fontWeight = FontWeight.Bold
            )

            if (model.isFilled) {

                Text("Doanh thu ${MoneyFormatter.format(model.revenue)}")
                Text("GTGT ${MoneyFormatter.format(model.vatTax)}")
                Text("TNCN ${MoneyFormatter.format(model.personalTax)}")

            } else {

                Text(
                    "Chưa nhập",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}