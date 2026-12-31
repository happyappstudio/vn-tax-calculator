package com.happyappstudio.vntax.ui.components

import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.ui.business.utils.example
import com.happyappstudio.vntax.ui.business.utils.formatRate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessTypeDropdown(
    selected: BusinessType,
    onSelected: (BusinessType) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

        FieldLabel("Ngành nghề")

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {

            OutlinedTextField(
                value = selected.label,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                BusinessType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = {
                            Column(Modifier.padding(vertical = 6.dp)) {
                                Text(
                                    type.label,
                                    fontSize = TextSize.Body,
                                    fontWeight = if (type == selected) FontWeight.SemiBold
                                    else FontWeight.Normal
                                )
                                Hint(type.example)
                            }
                        },
                        onClick = {
                            expanded = false
                            onSelected(type)
                        }
                    )
                }
            }
        }

        Hint(
            "Thuế GTGT ${formatRate(selected.vatRateBps)} doanh thu, " +
                    "thuế TNCN ${formatRate(selected.personalRateBps)} phần vượt 1 tỷ"
        )
    }
}
