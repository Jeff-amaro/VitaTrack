package com.amaro.vitatrack.core.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions

@Composable
fun VitaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions =
        KeyboardOptions.Default,
    supportingText: String? = null
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = VitaDimensions.inputHeight
            ),
        label = {
            Text(text = label)
        },
        placeholder = {
            Text(text = placeholder)
        },
        enabled = enabled,
        isError = isError,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        supportingText = if (supportingText != null) {
            {
                Text(text = supportingText)
            }
        } else {
            null
        },
        shape = RoundedCornerShape(
            VitaDimensions.radiusMedium
        )
    )
}