package com.happyappstudio.vntax.ui.business

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.input.pointer.pointerInput
import com.happyappstudio.vntax.core.utils.MoneyFormatter

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import com.happyappstudio.vntax.ui.components.AppButton
import com.happyappstudio.vntax.ui.components.AppOutlinedButton

@Composable
fun BusinessMonthlyQuickEditSheet(
    month: Int,
    revenueInit: Long,
    expenseInit: Long?,
    onSave: (Long, Long?) -> Unit,
    onDelete: () -> Unit
) {

    val focusManager = LocalFocusManager.current

    var revenue by remember {
        mutableStateOf(
            if (revenueInit == 0L) "" else revenueInit.toString()
        )
    }

    var expense by remember {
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
                text = "Tháng $month",
                style = MaterialTheme.typography.titleMedium
            )

            // ===== REVENUE =====

            OutlinedTextField(
                value = MoneyFormatter.format(revenue.toLongOrNull() ?: 0),
                onValueChange = { input ->

                    val digits = input.filter { it.isDigit() }

                    revenue = digits
                },
                label = { Text("Doanh thu") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // ===== EXPENSE =====

            OutlinedTextField(
                value = MoneyFormatter.format(expense.toLongOrNull()),
                onValueChange = { input ->

                    val digits = input.filter { it.isDigit() }

                    expense = digits
                },
                label = { Text("Chi phí") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // ===== ACTION BUTTONS =====

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (revenueInit != 0L || expenseInit != null) {
                    AppOutlinedButton(
                        text = "Xoá",
                        onClick = { onDelete() },
                        modifier = Modifier.weight(1f)
                    )
                }

                AppButton(
                    text = "Lưu",
                    onClick = {

                        val revenueLong =
                            revenue.toLongOrNull() ?: 0

                        val expenseLong =
                            expense.toLongOrNull()

                        onSave(
                            revenueLong,
                            expenseLong
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}