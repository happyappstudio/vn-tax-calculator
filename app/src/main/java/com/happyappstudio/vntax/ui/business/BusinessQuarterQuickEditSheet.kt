package com.happyappstudio.vntax.ui.business

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.components.AppButton
import com.happyappstudio.vntax.ui.components.AppOutlinedButton

@Composable
fun BusinessQuarterQuickEditSheet(
    quarter: Int,
    revenueInit: Long,
    expenseInit: Long?,
    onSave: (Long, Long?) -> Unit,
    onDelete: () -> Unit
) {

    val focusManager = LocalFocusManager.current

    var revenueDigits by remember {
        mutableStateOf(
            if (revenueInit == 0L) "" else revenueInit.toString()
        )
    }

    var expenseDigits by remember {
        mutableStateOf(
            expenseInit?.toString() ?: ""
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures {
                    focusManager.clearFocus()
                }
            }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Quý $quarter",
                style = MaterialTheme.typography.titleMedium
            )

            // ===== DOANH THU =====
            OutlinedTextField(
                value = MoneyFormatter.format(
                    revenueDigits.toLongOrNull()
                ),
                onValueChange = { input ->

                    val digits = input.filter { it.isDigit() }

                    revenueDigits = digits
                },
                label = { Text("Doanh thu quý") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // ===== CHI PHÍ =====
            OutlinedTextField(
                value = MoneyFormatter.format(
                    expenseDigits.toLongOrNull()
                ),
                onValueChange = { input ->

                    val digits = input.filter { it.isDigit() }

                    expenseDigits = digits
                },
                label = { Text("Chi phí quý") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // ===== BUTTON ROW =====

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (revenueInit != 0L || expenseInit != null) {
                    AppOutlinedButton(
                        text = "Xoá",
                        onClick = {
                            focusManager.clearFocus()
                            onDelete()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                AppButton(
                    text = "Lưu",
                    onClick = {

                        focusManager.clearFocus()

                        val revenue =
                            revenueDigits.toLongOrNull() ?: 0

                        val expense =
                            expenseDigits.toLongOrNull()

                        onSave(
                            revenue,
                            expense
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}