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
import com.happyappstudio.vntax.ui.settlement.MonthUiModel

@Composable
fun MonthGrid(
    months: List<MonthUiModel>,
    onMonthClick: (Int) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        months.chunked(3).forEach { rowMonths ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowMonths.forEach { month ->
                    MonthItem(
                        model = month,
                        modifier = Modifier.weight(1f),
                        onClick = { onMonthClick(month.month) }
                    )
                }

                if (rowMonths.size < 3) {
                    repeat(3 - rowMonths.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun MonthItem(
    model: MonthUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val grossColor = MaterialTheme.colorScheme.primary
    val nonTaxableColor = Color(0xFF3D3542)
    val insuranceColor = Color(0xFF009688)
    val dependentColor = Color(0xFFFF9800)

    Card(
        modifier = modifier
            .clickable { onClick() },
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            2.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = "Tháng ${model.month}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            // Dòng 1: Lương tháng
            Text(
                text = if (model.isFilled)
                    MoneyFormatter.format(model.gross)
                else
                    "—",
                color = if (model.isFilled) grossColor
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            // Dòng 2: Phụ cấp không tính thuế
            Text(
                text = if (model.isFilled)
                    MoneyFormatter.format(model.nonTaxableAllowance)
                else
                    "—",
                color = if (model.isFilled) nonTaxableColor
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            // Dòng 3: Insurance base
            Text(
                text = if (model.isFilled)
                    MoneyFormatter.format(model.insuranceBase ?: 0)
                else
                    "—",
                color = if (model.isFilled) insuranceColor
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            // Dòng 4: Dependents
            Text(
                text = if (model.isFilled)
                    "Phụ thuộc: ${model.dependents}"
                else
                    "Chưa nhập",
                color = if (model.isFilled) dependentColor
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
