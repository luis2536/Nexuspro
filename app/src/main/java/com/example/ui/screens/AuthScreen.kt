package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BusinessNiche
import com.example.data.model.UserRole
import com.example.ui.components.SyntropyLabsSignatureFooter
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    isSigningIn: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onGoogleSignIn: (
        companyName: String,
        role: UserRole,
        niche: BusinessNiche
    ) -> Unit
) {
    var workspaceCompany by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.ADMIN) }
    var selectedNiche by remember { mutableStateOf(BusinessNiche.RESTAURANT) }

    val accent = selectedNiche.accentColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NexusBg, Color(0xFF0A1428), NexusBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Enterprise Graphic Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(AccentEmerald.copy(alpha = 0.7f), AccentCyan.copy(alpha = 0.6f))
                    )
                ),
                color = NexusCard
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_saas_hero_1794571747595),
                        contentDescription = "Centro de comando SaaS Nexus Ops Pro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        NexusBg.copy(alpha = 0.25f),
                                        NexusBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_enterprise_badge_1794571746391),
                            contentDescription = "Emblema empresarial",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "NEXUS OPS PRO",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = AccentEmerald.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = "CLOUD + LOCAL",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentEmerald,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "POS Multi-Nicho, City Smart LOPPM, Estudio Gemini IA y Cloud Firestore",
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                        }
                    }
                }
            }

            if (authError != null) {
                Surface(
                    color = StatusDanger.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = authError,
                        color = StatusDanger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            // Google Identity + Workspace Role Configuration Card
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, null, tint = AccentEmerald, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = "Acceso Seguro con Google",
                                style = MaterialTheme.typography.titleMedium,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Autenticación oficial Firebase + sincronización Cloud Firestore",
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = workspaceCompany,
                        onValueChange = { workspaceCompany = it; onClearError() },
                        label = { Text("Empresa / Alcaldía / Sucursal (Opcional)") },
                        placeholder = { Text(selectedNiche.defaultBusinessName) },
                        leadingIcon = { Icon(Icons.Default.Business, null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_workspace_company_input")
                    )

                    Text(
                        text = "Rol inicial del espacio de trabajo",
                        fontSize = 12.sp,
                        color = NexusTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = role == selectedRole,
                                onClick = { selectedRole = role; onClearError() },
                                leadingIcon = { Icon(Icons.Default.Badge, null, modifier = Modifier.size(14.dp)) },
                                label = { Text(role.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    Text(
                        text = "Rubro principal inicial",
                        fontSize = 12.sp,
                        color = NexusTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BusinessNiche.entries.forEach { niche ->
                            FilterChip(
                                selected = niche == selectedNiche,
                                onClick = { selectedNiche = niche; onClearError() },
                                label = { Text(niche.defaultBusinessName, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = niche.accentColor.copy(alpha = 0.22f),
                                    selectedLabelColor = niche.accentColor
                                )
                            )
                        }
                    }

                    Button(
                        onClick = { onGoogleSignIn(workspaceCompany, selectedRole, selectedNiche) },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                color = NexusBg,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Conectando con Google...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.google_sign_in_cta),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Surface(
                        color = NexusCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CloudDone, null, tint = AccentCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Al ingresar podrás alternar roles de demostración (Alcalde, Cajero POS, Campo o Cliente), abrir Estudio Gemini IA, GPS en vivo y Gemelo Digital 3D.",
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }
                }
            }

            SyntropyLabsSignatureFooter(accentColor = accent)
        }
    }
}
