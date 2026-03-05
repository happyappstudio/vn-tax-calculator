package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isCurrency: Boolean = false,
    error: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true
) {

    Column(modifier = modifier.fillMaxWidth()) {

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = { input ->

                if (isCurrency) {

                    val digitsOnly = input.filter { it.isDigit() }

                    val normalized = digitsOnly
                        .trimStart('0')
                        .ifEmpty { if (digitsOnly.isNotEmpty()) "0" else "" }

                    onValueChange(normalized)

                } else {
                    onValueChange(input)
                }
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            placeholder = {
                placeholder?.let { Text(it) }
            },

            leadingIcon =
                if (leadingIcon != null) {
                    { Icon(leadingIcon, contentDescription = null) }
                } else null,

            trailingIcon =
                if (trailingIcon != null) {
                    { Icon(trailingIcon, contentDescription = null) }
                } else null,

            keyboardOptions = KeyboardOptions(
                keyboardType = if (isCurrency) KeyboardType.Number else keyboardType
            ),

            visualTransformation =
                if (isCurrency) CurrencyVisualTransformation()
                else VisualTransformation.None,

            shape = RoundedCornerShape(14.dp)
        )

        if (error != null) {

            Spacer(Modifier.height(4.dp))

            Text(
                text = error,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}