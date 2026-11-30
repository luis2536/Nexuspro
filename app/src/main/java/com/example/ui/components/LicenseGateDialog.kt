package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger

@Composable
fun LicenseGateDialog(
    featureName: String,
    onActivate: (code: String, onResult: (Boolean) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.WorkspacePremium, null, tint = AccentAmber, modifier = Modifier.size(24.dp))
                Column {
                    Text(
                        text = "Licencia Nexus Ops Pro",
                        style = MaterialTheme.typography.titleMedium,
                        color = NexusTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Requerida para: $featureName",
                        fontSize = 11.sp,
                        color = AccentAmber
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = NexusCardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ProBenefitLine("City Smart Gobernador y Presidente Nacional (24 Estados)")
                        ProBenefitLine("Multi-Vista en paralelo y Agentes IA Gemini + Visión")
                        ProBenefitLine("Hub Redes Sociales + Copywriter IA de Campañas")
                        ProBenefitLine("Exportación e Importación completa de BD en JSON")
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        codeInput = it
                        errorMsg = null
                    },
                    label = { Text("Código de Activación Pro") },
                    placeholder = { Text("Ingresa tu código de 8 dígitos") },
                    leadingIcon = { Icon(Icons.Default.Key, null, tint = AccentCyan) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pro_license_dialog_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusDanger
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = codeInput.trim()
                    if (trimmed.isEmpty()) {
                        errorMsg = "Ingresa el código de licencia para activar."
                    } else {
                        onActivate(trimmed) { ok ->
                            if (ok) {
                                onDismiss()
                            } else {
                                errorMsg = "Código inválido. Verifica e intenta nuevamente."
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = NexusBg),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("pro_license_submit_button")
            ) {
                Icon(Icons.Default.Verified, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Activar Pro", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = NexusTextSecondary)
            }
        }
    )
}

@Composable
private fun ProBenefitLine(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text("•", fontFamily = JetBrainsMono, color = AccentEmerald, fontWeight = FontWeight.Bold)
        Text(text, fontSize = 11.sp, color = NexusTextPrimary)
    }
}
