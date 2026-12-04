package mg.repartition.facture.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.repartition.facture.AppViewModel
import mg.repartition.facture.logic.Money
import mg.repartition.facture.pdf.PdfFormat

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val cs = MaterialTheme.colorScheme
    val format by vm.format.collectAsStateWithLifecycle()
    val mode by vm.themeMode.collectAsStateWithLifecycle()
    val savedFee by vm.defaultFee.collectAsStateWithLifecycle()
    var fee by remember { mutableStateOf(savedFee) }
    val feeErr = Money.check(fee)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Paramètres", "Préférences de l'application", Icons.Filled.Settings)

        AppCard {
            SectionTitle("Apparence", Icons.Filled.Palette)
            Spacer(Modifier.size(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeMode.values().forEach { m ->
                    ChoiceCard(
                        selected = mode == m,
                        icon = when (m) {
                            ThemeMode.SYSTEM -> Icons.Filled.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Filled.LightMode
                            ThemeMode.DARK -> Icons.Filled.DarkMode
                        },
                        title = m.label,
                        subtitle = null,
                        onClick = { vm.setThemeMode(m) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AppCard {
            SectionTitle("Format PDF par défaut", Icons.Filled.PictureAsPdf)
            Spacer(Modifier.size(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PdfFormat.values().forEach { f ->
                    ChoiceCard(
                        selected = format == f,
                        icon = if (f == PdfFormat.COMPACT) Icons.Filled.GridView else Icons.Filled.ViewAgenda,
                        title = f.label,
                        subtitle = if (f == PdfFormat.COMPACT) "jusqu'à 6 / page" else "2 / page",
                        onClick = { vm.setFormat(f) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AppCard {
            SectionTitle("Frais fixes par défaut", Icons.Filled.AccountBalanceWallet)
            Spacer(Modifier.size(10.dp))
            OutlinedTextField(
                value = fee,
                onValueChange = {
                    fee = it
                    if (Money.check(it) == null) vm.setDefaultFee(it.trim())
                },
                label = { Text("Pour les nouvelles installations") },
                leadingIcon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
                suffix = { Text("Ar") },
                isError = feeErr != null,
                supportingText = feeErr?.let { { Text(it) } },
                singleLine = true,
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        }

        AppCard(container = cs.secondaryContainer, borderColor = cs.secondaryContainer) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = cs.onSecondaryContainer)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Répartition Facture 1.0 — fonctionne entièrement hors ligne. " +
                        "Aucune donnée n'est envoyée sur Internet : tout reste sur votre téléphone.",
                    color = cs.onSecondaryContainer
                )
            }
        }
    }
}
