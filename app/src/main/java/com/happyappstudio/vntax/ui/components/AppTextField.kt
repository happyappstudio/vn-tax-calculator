package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isCurrency: Boolean = false,
    error: String? = null,
    modifier: Modifier = Modifier
) {

    OutlinedTextField(
        value = value,
        onValueChange = { input ->

            if (isCurrency) {

                // Chỉ giữ lại ký tự số
                val digitsOnly = input.filter { it.isDigit() }

                // Không cho nhập số 0 đứng đầu nhiều lần (optional)
                val normalized = digitsOnly.trimStart('0')
                    .ifEmpty { if (digitsOnly.isNotEmpty()) "0" else "" }

                onValueChange(normalized)

            } else {
                onValueChange(input)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isCurrency) KeyboardType.Number else keyboardType
        ),
        visualTransformation = if (isCurrency)
            CurrencyVisualTransformation()
        else
            VisualTransformation.None,
        isError = error != null,
        supportingText = {
            if (error != null) {
                Text(text = error)
            }
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}