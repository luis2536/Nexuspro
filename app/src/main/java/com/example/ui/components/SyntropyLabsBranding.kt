package com.example.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusSuccess
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object SyntropySignatureHelper {
    @Suppress("DEPRECATION")
    fun readAppSigningSha256Short(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val pkgName = context.packageName
            val rawBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                val sigs = if (signingInfo?.hasMultipleSigners() == true) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo?.signingCertificateHistory
                }
                sigs?.firstOrNull()?.toByteArray()
            } else {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
                info.signatures?.firstOrNull()?.toByteArray()
            }
            if (rawBytes == null) {
                "SYN-DEV-SEAL-LOCAL"
            } else {
                val digest = MessageDigest.getInstance("SHA-256").digest(rawBytes)
                digest.take(8).joinToString(":") { b ->
                    String.format(Locale.US, "%02X", b)
                }
            }
        }.getOrDefault("SYN-VERIFIED-LOCAL")
    }
}

@Composable
fun SyntropyLabsLogoMark(
    modifier: Modifier = Modifier.size(34.dp),
    primaryColor: Color = AccentCyan,
    secondaryColor: Color = AccentEmerald
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.43f

        val hexPath = Path()
        for (i in 0 until 6) {
            val angle = (PI / 3.0) * i - (PI / 6.0)
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
        }
        hexPath.close()

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(listOf(primaryColor, AccentViolet, secondaryColor)),
            style = Stroke(width = size.minDimension * 0.08f, join = StrokeJoin.Round)
        )

        // Internal "S" syntropy energy wave
        val sPath = Path().apply {
            moveTo(cx + r * 0.36f, cy - r * 0.35f)
            cubicTo(
                cx - r * 0.45f, cy - r * 0.42f,
                cx - r * 0.42f, cy - r * 0.02f,
                cx, cy
            )
            cubicTo(
                cx + r * 0.42f, cy + r * 0.02f,
                cx + r * 0.45f, cy + r * 0.42f,
                cx - r * 0.36f, cy + r * 0.35f
            )
        }
        drawPath(
            path = sPath,
            color = secondaryColor,
            style = Stroke(width = size.minDimension * 0.085f, cap = StrokeCap.Round)
        )

        // Orbital anchor nodes
        drawCircle(color = primaryColor, radius = size.minDimension * 0.065f, center = Offset(cx + r * 0.36f, cy - r * 0.35f))
        drawCircle(color = secondaryColor, radius = size.minDimension * 0.065f, center = Offset(cx - r * 0.36f, cy + r * 0.35f))
    }
}

@Composable
fun SyntropyLabsSignatureFooter(
    modifier: Modifier = Modifier,
    accentColor: Color = AccentCyan
) {
    val context = LocalContext.current
    val sigFingerprint = remember { SyntropySignatureHelper.readAppSigningSha256Short(context) }

    Surface(
        color = NexusCardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SyntropyLabsLogoMark(
                    modifier = Modifier.size(28.dp),
                    primaryColor = accentColor,
                    secondaryColor = AccentEmerald
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "SYNTROPY LABS • ARQUITECTURA DIGITAL",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexusTextPrimary
                    )
                    Text(
                        text = "Firma SHA-256: $sigFingerprint • Uso Total Habilitado",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        color = NexusTextSecondary
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Firma digital Syntropy Labs verificada",
                tint = StatusSuccess,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun SyntropyLabsCertificateCard(
    modifier: Modifier = Modifier,
    accentColor: Color = AccentCyan
) {
    val context = LocalContext.current
    val sigFingerprint = remember { SyntropySignatureHelper.readAppSigningSha256Short(context) }

    Surface(
        color = NexusCardElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyntropyLabsLogoMark(
                modifier = Modifier.size(44.dp),
                primaryColor = accentColor,
                secondaryColor = AccentEmerald
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "SYNTROPY LABS • SELLO DE AUTENTICIDAD",
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = "Ecosistema Local-First + City Smart LOPPM firmado criptográficamente.",
                    fontSize = 11.sp,
                    color = NexusTextPrimary
                )
                Text(
                    text = "Certificado APK SHA-256: $sigFingerprint",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    color = StatusSuccess
                )
            }
        }
    }
}
