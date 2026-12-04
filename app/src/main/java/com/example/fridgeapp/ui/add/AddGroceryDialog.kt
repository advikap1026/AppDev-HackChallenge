package com.example.fridgeapp.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.fridgeapp.ui.components.DialogTitle
import com.example.fridgeapp.ui.components.ErrorText
import com.example.fridgeapp.ui.components.FloatingCard
import com.example.fridgeapp.ui.components.OutlinedField
import com.example.fridgeapp.ui.components.SaveButton

/** "Add to Grocery List" popup: just a name and Save. */
@Composable
fun AddGroceryDialog(error: String?, onDismiss: () -> Unit, onSave: (String) -> Unit, onEdit: () -> Unit = {}) {
    var name by remember { mutableStateOf("") }
    FloatingCard(onDismiss = onDismiss) {
        Column(Modifier.padding(start = 19.dp, end = 19.dp, top = 18.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DialogTitle("Add to Grocery List", onClose = onDismiss)
            OutlinedField(
                label = "Food Name",
                value = name,
                onValueChange = { name = it; onEdit() },
                placeholder = "Oat milk",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            ErrorText(error)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                SaveButton(onClick = { onSave(name) }, enabled = name.isNotBlank())
            }
        }
    }
}
