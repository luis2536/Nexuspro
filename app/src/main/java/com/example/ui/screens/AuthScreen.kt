package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserAccountEntity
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
    existingUsers: List<UserAccountEntity>,
    authError: String?,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (
        fullName: String,
        email: String,
        companyName: String,
        role: UserRole,
        niche: BusinessNiche,
        password: String
    ) -> Unit,
    onQuickLogin: (userId: String) -> Unit
) {
    // 0 = Registro de Usuario / Empresa, 1 = Iniciar Sesión
    var authTab by remember { mutableIntStateOf(0) }

    // Registration fields
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regCompany by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(UserRole.ADMIN) }
    var regNiche by remember { mutableStateOf(BusinessNiche.RESTAURANT) }
    var regPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }

    // Login fields
    var loginEmail by remember { mutableStateOf("admin@nexusops.pro") }
    var loginPassword by remember { mutableStateOf("1234") }
    var showLoginPassword by remember { mutableStateOf(false) }

    val accent = if (authTab == 0) regNiche.accentColor else AccentEmerald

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
                        .height(168.dp)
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
                                        text = "SAAS LOCAL",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentEmerald,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Ecosistema Empresarial Multi-Nicho • POS, Inventario & Operaciones",
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusTextSecondary
                            )
                        }
                    }
                }
            }

            // Segmented Auth Switcher
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = authTab == 0,
                    onClick = {
                        authTab = 0
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Registrar Cuenta", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("auth_tab_register")
                )
                SegmentedButton(
                    selected = authTab == 1,
                    onClick = {
                        authTab = 1
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Iniciar Sesión", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("auth_tab_login")
                )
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

            if (authTab == 0) {
                // SAAS USER & WORKSPACE REGISTRATION
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Alta de Usuario y Espacio Empresarial",
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it; onClearError() },
                            label = { Text("Nombre Completo *") },
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_name_input")
                        )

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it; onClearError() },
                            label = { Text("Correo Corporativo *") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_email_input")
                        )

                        OutlinedTextField(
                            value = regCompany,
                            onValueChange = { regCompany = it },
                            label = { Text("Nombre de tu Empresa / Sucursal") },
                            placeholder = { Text(regNiche.defaultBusinessName) },
                            leadingIcon = { Icon(Icons.Default.Business, null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_company_input")
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it; onClearError() },
                            label = { Text("Contraseña o PIN (mín. 4 dígitos) *") },
                            leadingIcon = { Icon(Icons.Default.Lock, null) },
                            trailingIcon = {
                                IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                    Icon(
                                        if (showRegPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Mostrar contraseña"
                                    )
                                }
                            },
                            visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_password_input")
                        )

                        Text("Rol Operativo SaaS", fontSize = 12.sp, color = NexusTextSecondary, fontWeight = FontWeight.Medium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            UserRole.entries.forEach { role ->
                                FilterChip(
                                    selected = role == regRole,
                                    onClick = { regRole = role },
                                    leadingIcon = { Icon(Icons.Default.Badge, null, modifier = Modifier.size(14.dp)) },
                                    label = { Text(role.label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.copy(alpha = 0.22f),
                                        selectedLabelColor = accent
                                    )
                                )
                            }
                        }

                        Text("Rubro Principal", fontSize = 12.sp, color = NexusTextSecondary, fontWeight = FontWeight.Medium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BusinessNiche.entries.forEach { niche ->
                                FilterChip(
                                    selected = niche == regNiche,
                                    onClick = { regNiche = niche },
                                    label = { Text(niche.defaultBusinessName, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = niche.accentColor.copy(alpha = 0.22f),
                                        selectedLabelColor = niche.accentColor
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onRegister(
                                    regName,
                                    regEmail,
                                    regCompany,
                                    regRole,
                                    regNiche,
                                    regPassword
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("reg_submit_button")
                        ) {
                            Icon(Icons.Default.VerifiedUser, null)
                            Spacer(Modifier.width(8.dp))
                            Text("CREAR CUENTA Y ENTRAR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // LOGIN CARD
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Acceso Corporativo Local",
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it; onClearError() },
                            label = { Text("Correo Corporativo") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it; onClearError() },
                            label = { Text("Contraseña / PIN") },
                            leadingIcon = { Icon(Icons.Default.Lock, null) },
                            trailingIcon = {
                                IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                    Icon(
                                        if (showLoginPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Mostrar contraseña"
                                    )
                                }
                            },
                            visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { onLogin(loginEmail, loginPassword) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_submit_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Login, null)
                            Spacer(Modifier.width(8.dp))
                            Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick 1-Tap Access for Existing / Demo Accounts
            if (existingUsers.isNotEmpty()) {
                Surface(
                    color = NexusCardElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Bolt, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Acceso Rápido 1-Clic (Cuentas Demo / Locales)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan
                            )
                        }

                        existingUsers.forEach { user ->
                            val userNiche = BusinessNiche.fromCode(user.nicheCode)
                            Surface(
                                color = NexusCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NexusBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onQuickLogin(user.id) }
                                    .testTag("quick_login_${user.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(userNiche.accentColor.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.fullName.take(1).uppercase(java.util.Locale.getDefault()),
                                                fontWeight = FontWeight.Bold,
                                                color = userNiche.accentColor
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(user.fullName, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 13.sp)
                                            Text("${user.companyName} • ${user.role}", fontSize = 11.sp, color = NexusTextSecondary)
                                        }
                                    }
                                    Text(
                                        text = "Entrar →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = userNiche.accentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SyntropyLabsSignatureFooter(accentColor = accent)
        }
    }
}
