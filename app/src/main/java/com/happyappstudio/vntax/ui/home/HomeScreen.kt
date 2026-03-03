package com.happyappstudio.vntax.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.ui.components.*

@Composable
fun HomeScreen(
    onNavigateSalary: () -> Unit = {},
    onNavigateBusiness: () -> Unit = {},
    onNavigateSettlement: () -> Unit = {}
) {

    var selectedYear by remember { mutableStateOf("2025") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Tax App",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        AppDropdown(
            label = "Năm áp dụng",
            value = selectedYear,
            options = listOf("2025", "2026"),
            onSelected = { selectedYear = it }
        )

        Spacer(modifier = Modifier.height(32.dp))

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateSalary() }
        ) {
            Text(
                text = "TNCN Theo Tháng",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tính thuế lương theo từng tháng")
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateBusiness() }
        ) {
            Text(
                text = "Hộ Kinh Doanh",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tính TNCN + GTGT")
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateSettlement() }
        ) {
            Text(
                text = "Quyết Toán Năm",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("So sánh đã nộp và phải nộp")
        }
    }
}