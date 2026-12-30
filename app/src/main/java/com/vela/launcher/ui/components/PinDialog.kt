package com.vela.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.vela.launcher.domain.engine.PinSecurity
import com.vela.launcher.ui.i18n.VelaLocal

@Composable
fun PinDialog(
    isCreatingNewPin: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmitPin: (String) -> Unit,
    onResetPin: (() -> Unit)? = null
) {
    val strings = VelaLocal.strings
    var pinInput by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isCreatingNewPin) strings.pinCreateTitle else strings.pinEnterTitle,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= PinSecurity.MAX_PIN_LENGTH && it.all(Char::isDigit)) pinInput = it },
                    label = { Text(if (strings.isArabic) "رمز PIN" else "PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isCreatingNewPin) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmInput,
                        onValueChange = { if (it.length <= PinSecurity.MAX_PIN_LENGTH && it.all(Char::isDigit)) confirmInput = it },
                        label = { Text(if (strings.isArabic) "تأكيد رمز PIN" else "Confirm PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val activeError = localError ?: errorMessage
                if (!activeError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!isCreatingNewPin && onResetPin != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onResetPin) {
                            Text(strings.pinResetAction)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (!PinSecurity.isValidPinFormat(pinInput)) {
                        localError = if (strings.isArabic) {
                            "يجب أن يتكون الرمز من 4 إلى 8 أرقام"
                        } else {
                            "PIN must be 4–8 digits"
                        }
                        return@TextButton
                    }
                    if (isCreatingNewPin && pinInput != confirmInput) {
                        localError = if (strings.isArabic) "الرمزان غير متطابقين" else "PINs do not match"
                        return@TextButton
                    }
                    localError = null
                    onSubmitPin(pinInput)
                }
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
