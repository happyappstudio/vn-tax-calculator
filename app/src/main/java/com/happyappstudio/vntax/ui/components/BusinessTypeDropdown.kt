package com.happyappstudio.vntax.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happyappstudio.vntax.core.business.BusinessType

@Composable
fun BusinessTypeDropdown(
    selected: BusinessType,
    onSelected: (BusinessType) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    Column {

        Text(
            text = "Ngành nghề",
            style = MaterialTheme.typography.labelMedium
        )

        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {

            Column(
                modifier = Modifier.padding(12.dp)
            ) {

                Text(
                    text = selected.label,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "GTGT ${selected.vatRate * 100}% • TNCN ${selected.personalRate * 100}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {

            BusinessType.values().forEach { type ->

                DropdownMenuItem(

                    text = {

                        Column {

                            Text(type.label)

                            Text(
                                "GTGT ${type.vatRate * 100}% • TNCN ${type.personalRate * 100}%",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },

                    onClick = {
                        onSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}