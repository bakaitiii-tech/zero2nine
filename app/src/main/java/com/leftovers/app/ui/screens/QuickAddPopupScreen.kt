package com.leftovers.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leftovers.app.data.TxType
import com.leftovers.app.data.withTags
import com.leftovers.app.ui.AppViewModelProvider
import com.leftovers.app.ui.components.CategoryIcon
import com.leftovers.app.ui.components.KeypadKey
import com.leftovers.app.ui.icons.Lucide
import com.leftovers.app.ui.theme.LocalAppColors
import com.leftovers.app.util.LocalMoney

@Composable
fun QuickAddPopupScreen(
    onClose: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: EditorViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val colors = LocalAppColors.current
    val money = LocalMoney.current
    val context = LocalContext.current
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    var tag by rememberSaveable { mutableStateOf("") }
    var categoriesOpen by remember { mutableStateOf(false) }
    val visibleCategories = viewModel.sortedCategories(categories, history)

    LaunchedEffect(viewModel.type, visibleCategories) {
        if (visibleCategories.none { it.id == viewModel.categoryId }) {
            visibleCategories.firstOrNull()?.let { viewModel.selectCategory(it.id) }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().height(22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Quick add", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(50)).clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.X, contentDescription = "Close", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))

        Row(
            Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                Modifier.weight(0.95f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().height(30.dp).clip(RoundedCornerShape(12.dp)).background(colors.glass),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuickTypeButton(
                        "Expense",
                        viewModel.type == TxType.EXPENSE,
                        Modifier.weight(1f),
                    ) { viewModel.selectKind(EntryKind.EXPENSE) }
                    QuickTypeButton(
                        "Income",
                        viewModel.type == TxType.INCOME,
                        Modifier.weight(1f),
                    ) { viewModel.selectKind(EntryKind.INCOME) }
                }

                val selected = visibleCategories.firstOrNull { it.id == viewModel.categoryId }
                Box {
                    Row(
                        Modifier.fillMaxWidth().height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.glass)
                            .border(1.dp, colors.borderTop, RoundedCornerShape(10.dp))
                            .clickable { categoriesOpen = true }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        selected?.let { CategoryIcon(it.emoji, it.color, size = 20.dp) }
                        Text(
                            selected?.name ?: "Category",
                            Modifier.weight(1f).padding(start = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected == null) colors.textTertiary else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(Lucide.ChevronDown, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(14.dp))
                    }
                    DropdownMenu(expanded = categoriesOpen, onDismissRequest = { categoriesOpen = false }) {
                        visibleCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { CategoryIcon(category.emoji, category.color, size = 24.dp) },
                                onClick = {
                                    viewModel.selectCategory(category.id)
                                    categoriesOpen = false
                                },
                            )
                        }
                    }
                }

                QuickEntryField(viewModel.note, { viewModel.note = it }, "Entry")
                QuickEntryField(tag, { tag = it }, "#tag")
            }

            Column(
                Modifier.weight(1.05f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val amount = viewModel.amountText
                Text(
                    if (amount.isBlank()) "${money.symbol}0" else money.symbol + money.groupInput(amount),
                    Modifier.fillMaxWidth().height(24.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
                listOf("123", "456", "789", ".0⌫").forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        row.forEach { key ->
                            QuickNumberKey(key, Modifier.weight(1f).height(22.dp)) {
                                when (key) {
                                    '.' -> viewModel.onKey(KeypadKey.Dot)
                                    '⌫' -> viewModel.onKey(KeypadKey.Erase)
                                    else -> viewModel.onKey(KeypadKey.Digit(key))
                                }
                            }
                        }
                    }
                }
                Box(
                    Modifier.fillMaxWidth().height(24.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (viewModel.amountMinor > 0 && selectedCategoryExists(visibleCategories, viewModel.categoryId)) colors.accent else colors.glassStrong)
                        .clickable(enabled = viewModel.amountMinor > 0 && selectedCategoryExists(visibleCategories, viewModel.categoryId)) {
                            val cleanTag = tag.trim().removePrefix("#")
                                .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                                .take(30)
                            viewModel.note = withTags(viewModel.note, listOfNotNull(cleanTag.takeIf { it.isNotEmpty() }))
                            if (!viewModel.save(onSaved, money::format)) {
                                android.widget.Toast.makeText(context, "Enter an amount and choose a category", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Add",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (viewModel.amountMinor > 0 && selectedCategoryExists(visibleCategories, viewModel.categoryId)) colors.onAccent else colors.textTertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTypeButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier.fillMaxSize()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) colors.accent else colors.glass)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) colors.onAccent else colors.textSecondary, maxLines = 1)
    }
}

@Composable
private fun QuickEntryField(value: String, onChange: (String) -> Unit, placeholder: String) {
    val colors = LocalAppColors.current
    Box(
        Modifier.fillMaxWidth().height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.glass)
            .border(1.dp, colors.borderTop, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(placeholder, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary, maxLines = 1)
        }
        BasicTextField(
            value = value,
            onValueChange = { onChange(it.take(50)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accent),
        )
    }
}

@Composable
private fun QuickNumberKey(key: Char, modifier: Modifier, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier.clip(RoundedCornerShape(8.dp))
            .background(colors.glass)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (key == '⌫') {
            Icon(Lucide.Delete, contentDescription = "Delete digit", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
        } else {
            Text(key.toString(), style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp), color = colors.textPrimary)
        }
    }
}

private fun selectedCategoryExists(categories: List<com.leftovers.app.data.Category>, id: Long?): Boolean =
    id != null && categories.any { it.id == id }
