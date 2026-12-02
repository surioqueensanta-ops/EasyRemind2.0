package com.app.easyremind.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.app.easyremind.ui.theme.MediumShape

@Composable
fun ReminderDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val (dark, light) = neoShadowColors()
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val fieldWidth = maxWidth
            Row(
                modifier = Modifier.fillMaxWidth()
                    .softCard(MediumShape, dark, light, offset = 3.dp, elevation = 5.dp)
                    .background(colors.surface, MediumShape)
                    .clip(MediumShape)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(value, modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge, color = colors.onBackground)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.ArrowDropDown, contentDescription = null,
                    modifier = Modifier.size(24.dp), tint = colors.onSurfaceVariant)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(fieldWidth).heightIn(max = 248.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = colors.surface,
            ) {
                options.forEachIndexed { index, option ->
                    val isSelected = option == value
                    DropdownMenuItem(
                        text = { Text(option, style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) colors.onPrimaryContainer else colors.onSurface) },
                        onClick = { onSelect(index); expanded = false },
                        modifier = Modifier.padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colors.primaryContainer else Color.Transparent)
                            .semantics { selected = isSelected },
                    )
                }
            }
        }
    }
}
