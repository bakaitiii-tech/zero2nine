package com.leftovers.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leftovers.app.data.Category
import com.leftovers.app.data.TxType
import com.leftovers.app.data.withTags
import com.leftovers.app.ui.AppViewModelProvider
import com.leftovers.app.ui.components.CategoryIcon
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
    var categorySearch by rememberSaveable { mutableStateOf("") }
    val typeCategories = viewModel.sortedCategories(categories, history)
    val filteredCategories = remember(typeCategories, categorySearch) {
        typeCategories.filter { it.name.contains(categorySearch.trim(), ignoreCase = true) }
    }
    val canSave = viewModel.amountMinor > 0 &&
        selectedCategoryExists(typeCategories, viewModel.categoryId)

    LaunchedEffect(viewModel.type, categories, history) {
        if (typeCategories.none { it.id == viewModel.categoryId }) {
            typeCategories.firstOrNull()?.let { viewModel.selectCategory(it.id) }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
            .border(1.dp, colors.borderTop, RoundedCornerShape(26.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.glass)
                .border(1.dp, colors.borderTop, RoundedCornerShape(16.dp))
                .padding(start = 12.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                money.symbol,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textSecondary,
                maxLines = 1,
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (viewModel.amountText.isEmpty()) {
                    Text(
                        "0",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textTertiary,
                    )
                }
                BasicTextField(
                    value = viewModel.amountText,
                    onValueChange = viewModel::typeAmount,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(color = colors.textPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(colors.accent),
                )
            }
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.X,
                    contentDescription = "Close",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(5.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .height(30.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.glass),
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
        Spacer(Modifier.height(6.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CategorySearchField(
                    categorySearch,
                    onChange = { categorySearch = it.take(50) },
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                )
                if (filteredCategories.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().height(36.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            "No categories found",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textTertiary,
                        )
                    }
                } else {
                    LazyRow(
                        Modifier.fillMaxWidth().height(36.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(filteredCategories, key = { it.id }) { category ->
                            CategoryChip(
                                category = category,
                                selected = category.id == viewModel.categoryId,
                                onClick = { viewModel.selectCategory(category.id) },
                            )
                        }
                    }
                }
                QuickEntryField(
                    value = tag,
                    onChange = { tag = it.take(50) },
                    placeholder = "# Tag",
                    modifier = Modifier.fillMaxWidth().height(30.dp),
                )
            }

            Box(
                Modifier
                    .width(72.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (canSave) colors.accent else colors.glassStrong)
                    .clickable(enabled = canSave) {
                        val cleanTag = tag.trim().removePrefix("#")
                            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                            .take(30)
                        viewModel.note = withTags(viewModel.note, listOfNotNull(cleanTag.takeIf { it.isNotEmpty() }))
                        if (!viewModel.save(onSaved, money::format)) {
                            android.widget.Toast.makeText(
                                context,
                                "Enter an amount and choose a category",
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Add",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (canSave) colors.onAccent else colors.textTertiary,
                )
            }
        }
    }
}

@Composable
private fun QuickTypeButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) colors.accent else colors.glass)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onAccent else colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun CategorySearchField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.glass)
            .border(1.dp, colors.borderTop, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            Lucide.Search,
            contentDescription = "Search categories",
            tint = colors.textTertiary,
            modifier = Modifier.size(14.dp),
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text("Search category", style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            }
            BasicTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.labelSmall.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
            )
        }
    }
}

@Composable
private fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Row(
        Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) colors.accent else colors.glass)
            .border(1.dp, if (selected) colors.accent else colors.borderTop, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        CategoryIcon(category.emoji, category.color, size = 18.dp)
        Text(
            category.name,
            modifier = Modifier.widthIn(max = 110.dp),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.onAccent else colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickEntryField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.glass)
            .border(1.dp, colors.borderTop, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(placeholder, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accent),
        )
    }
}

private fun selectedCategoryExists(categories: List<Category>, id: Long?): Boolean =
    id != null && categories.any { it.id == id }
