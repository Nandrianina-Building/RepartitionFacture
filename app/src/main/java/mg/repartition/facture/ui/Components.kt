package mg.repartition.facture.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mg.repartition.facture.logic.CalcResult
import mg.repartition.facture.logic.Money

val CardShape = RoundedCornerShape(16.dp)
val ButtonShape = RoundedCornerShape(12.dp)

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    container: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

/** Pastille ronde colorée contenant une icône. */
@Composable
fun IconBadge(
    icon: ImageVector,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 40.dp
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

@Composable
fun SectionTitle(text: String, icon: ImageVector? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String? = null, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 46.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            if (subtitle != null) {
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, bold: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Petite tuile de statistique avec icône. */
@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    container: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(6.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = tint, maxLines = 1)
            Text(label, fontSize = 12.sp, color = tint.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
fun RowScope.BtnContent(icon: ImageVector, text: String) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(text, maxLines = 1)
}

@Composable
fun AppButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false
) {
    val m = modifier.fillMaxWidth()
    if (outlined) {
        OutlinedButton(onClick = onClick, enabled = enabled, shape = ButtonShape, modifier = m) {
            BtnContent(icon, text)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(),
            modifier = m
        ) { BtnContent(icon, text) }
    }
}

/** Carte de choix (format PDF, thème…) avec état sélectionné. */
@Composable
fun ChoiceCard(
    selected: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = if (selected) cs.primaryContainer else cs.surface),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) cs.primary else cs.outlineVariant)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon, contentDescription = null,
                tint = if (selected) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                textAlign = TextAlign.Center
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

/** Tableau détaillé du calcul (défilement horizontal pour les petits écrans). */
@Composable
fun ResultTable(calc: CalcResult) {
    val cs = MaterialTheme.colorScheme
    val widths = listOf(110.dp, 85.dp, 125.dp, 95.dp, 125.dp, 130.dp)
    val heads = listOf("Nom", "Appareils", "Part", "Frais fixes", "Total brut", "Montant final")

    @Composable
    fun cells(values: List<String>, bold: Boolean = false, finalColor: Color = cs.onSurface, textColor: Color = cs.onSurface) {
        Row {
            values.forEachIndexed { i, v ->
                Text(
                    v,
                    modifier = Modifier
                        .width(widths[i])
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    fontSize = 13.sp,
                    fontWeight = if (bold || i == 5) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == 5) finalColor else textColor,
                    textAlign = if (i == 0) TextAlign.Start else TextAlign.End,
                    maxLines = 2
                )
            }
        }
    }

    Column(Modifier.horizontalScroll(rememberScrollState())) {
        Column(Modifier.background(cs.primaryContainer)) {
            cells(heads, bold = true, finalColor = cs.onPrimaryContainer, textColor = cs.onPrimaryContainer)
        }
        calc.rows.forEachIndexed { idx, r ->
            Column(Modifier.background(if (idx % 2 == 1) cs.surfaceVariant.copy(alpha = 0.5f) else Color.Transparent)) {
                cells(
                    listOf(
                        r.name,
                        r.devices.toString(),
                        Money.ar(r.share),
                        Money.ar(r.fixedFee),
                        Money.ar(r.gross),
                        Money.ar(r.rounded)
                    ),
                    finalColor = cs.primary
                )
            }
        }
        HorizontalDivider(color = cs.outline)
        Column(Modifier.background(cs.secondaryContainer)) {
            cells(
                listOf("TOTAL", calc.totalDevices.toString(), "", "", "", Money.ar(calc.grandTotal)),
                bold = true,
                finalColor = cs.onSecondaryContainer,
                textColor = cs.onSecondaryContainer
            )
        }
    }
}
