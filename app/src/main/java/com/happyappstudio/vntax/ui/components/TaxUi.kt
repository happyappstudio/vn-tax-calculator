package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.border
import androidx.compose.ui.text.style.TextOverflow
import com.happyappstudio.vntax.ui.theme.TextSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import com.happyappstudio.vntax.ui.theme.SuccessGreen
import com.happyappstudio.vntax.ui.theme.WarningAmber
import com.happyappstudio.vntax.ui.theme.WarningBackground

private val CardShape = RoundedCornerShape(16.dp)

/** Khung cuộn dùng chung cho mọi màn hình. */
@Composable
fun ScreenColumn(
    padding: PaddingValues,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .consumeWindowInsets(padding)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun SectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(title, fontSize = TextSize.CardTitle, fontWeight = FontWeight.SemiBold)
                if (subtitle != null) Hint(subtitle)
            }
            content()
        }
    }
}

@Composable
fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = TextSize.Hint,
        lineHeight = TextSize.HintLine,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Con số quan trọng nhất của màn hình. */
@Composable
fun ResultHero(
    label: String,
    amount: Long,
    caption: String? = null,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(color)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = Color.White, fontSize = TextSize.Body)
        Text(
            MoneyFormatter.dong(amount),
            color = Color.White,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold
        )
        if (caption != null) {
            Text(caption, color = Color.White, fontSize = TextSize.Hint, lineHeight = TextSize.HintLine)
        }
    }
}

/** Một bước tính: tên, số tiền và cách tính hiện sẵn bên dưới. */
@Composable
fun BreakdownRow(
    label: String,
    value: String,
    note: String? = null,
    strong: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                fontSize = TextSize.Body,
                fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                value,
                fontSize = TextSize.Body,
                textAlign = TextAlign.End,
                fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium,
                color = valueColor
            )
        }
        if (note != null) Hint(note)
    }
}

@Composable
fun MinusRow(label: String, amount: Long, note: String? = null) {
    BreakdownRow(
        label = label,
        value = if (amount == 0L) MoneyFormatter.dong(0) else "− ${MoneyFormatter.dong(amount)}",
        note = note,
        valueColor = SuccessGreen
    )
}

@Composable
fun NoticeCard(text: String, warning: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(
                if (warning) WarningBackground
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            )
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            if (warning) Icons.Outlined.WarningAmber else Icons.Outlined.Info,
            contentDescription = if (warning) "Lưu ý" else "Thông tin",
            tint = if (warning) WarningAmber else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(text, fontSize = TextSize.Hint, lineHeight = TextSize.HintLine)
    }
}

data class Choice<T>(
    val value: T,
    val title: String,
    val description: String? = null
)

/** Các lựa chọn hiện sẵn cùng giải thích, thay cho menu thả xuống. */
@Composable
fun <T> ChoiceGroup(
    label: String,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        FieldLabel(label)

        choices.forEach { choice ->

            val isSelected = choice.value == selected

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else Color.Transparent
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(choice.value) }
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = null,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        choice.title,
                        fontSize = TextSize.Body,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (choice.description != null) Hint(choice.description)
                }
            }
        }
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text,
        fontSize = TextSize.Body,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SegmentedChoice(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (value, title) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                icon = {},
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    activeBorderColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(title, fontSize = TextSize.Hint, maxLines = 1)
            }
        }
    }
}

/** Ô nhập tiền, đọc lại số bằng chữ để tránh nhập thừa hoặc thiếu số 0. */
@Composable
fun MoneyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    error: String? = null
) {
    Column(modifier) {
        AppTextField(
            value = value,
            onValueChange = { if (it.length <= MAX_MONEY_DIGITS) onValueChange(it) },
            label = label,
            isCurrency = true,
            error = error,
            placeholder = "0"
        )
        val amount = value.toLongOrNull() ?: 0
        val readable = if (amount > 0) "= ${MoneyFormatter.readable(amount)}" else null
        val text = listOfNotNull(readable, hint).joinToString("\n")
        if (text.isNotEmpty() && error == null) Hint(text, Modifier.padding(top = 4.dp))
    }
}

private const val MAX_MONEY_DIGITS = 13

/** Ô của một tháng hoặc một quý, bấm để nhập. */
@Composable
fun PeriodTile(
    title: String,
    amount: Long?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val filled = amount != null
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (filled) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surface
            )
            .border(
                1.dp,
                if (filled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(title, fontSize = TextSize.Body, fontWeight = FontWeight.SemiBold)
        Text(
            if (amount != null) MoneyFormatter.readable(amount).removeSuffix(" đồng") else "+ Nhập",
            fontSize = TextSize.Hint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (filled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.primary
        )
    }
}

/** Lưới [PeriodTile], mỗi hàng [columns] ô. */
@Composable
fun PeriodGrid(
    amounts: List<Long?>,
    columns: Int,
    title: (Int) -> String,
    onClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        amounts.indices.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    PeriodTile(
                        title = title(i + 1),
                        amount = amounts[i],
                        modifier = Modifier.weight(1f),
                        onClick = { onClick(i + 1) }
                    )
                }
            }
        }
    }
}

/** Bọc phần kết quả và cuộn tới đó mỗi khi [trigger] đổi. */
@Composable
fun ResultAnchor(
    scrollState: ScrollState,
    trigger: Any?,
    content: @Composable ColumnScope.() -> Unit
) {
    var top by remember { mutableIntStateOf(0) }

    LaunchedEffect(trigger) {
        withFrameNanos { }
        withFrameNanos { }
        scrollState.animateScrollTo(top)
    }

    Column(
        modifier = Modifier.onGloballyPositioned { top = it.positionInParent().y.toInt() },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
