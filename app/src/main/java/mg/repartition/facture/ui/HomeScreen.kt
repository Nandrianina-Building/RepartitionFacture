package mg.repartition.facture.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mg.repartition.facture.AppViewModel
import mg.repartition.facture.data.BillData
import mg.repartition.facture.logic.Money
import mg.repartition.facture.logic.calc

@Composable
fun HomeScreen(vm: AppViewModel, data: BillData?, goTo: (Int) -> Unit) {
    if (data == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        HomeContent(vm, data, goTo)
    }
}

@Composable
private fun HomeContent(vm: AppViewModel, data: BillData, goTo: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bill = data.bill
    var month by remember(bill.id, bill.createdAt) { mutableStateOf(bill.month) }
    var total by remember(bill.id, bill.createdAt) { mutableStateOf(bill.total) }
    var fee by remember(bill.id, bill.createdAt) { mutableStateOf(bill.fixedFee) }
    var confirmNew by remember { mutableStateOf(false) }

    val totalErr = Money.check(total)
    val feeErr = Money.check(fee)

    // Enregistrement automatique dès que la saisie est valide.
    LaunchedEffect(month, total, fee) {
        if (month.isNotBlank() && totalErr == null && feeErr == null) {
            vm.updateDraft(month.trim(), total.trim(), fee.trim())
        }
    }

    val calc = data.calc()
    val devices = data.persons.sumOf { it.devices }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Carte principale
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = cs.primary)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Facture · ${bill.month}",
                        color = cs.onPrimary.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(Modifier.size(10.dp))
                Text("Total à collecter", color = cs.onPrimary.copy(alpha = 0.85f), fontSize = 13.sp)
                Text(
                    if (calc != null) Money.ar(calc.grandTotal) else "—",
                    style = MaterialTheme.typography.headlineLarge,
                    color = cs.onPrimary
                )
                if (calc != null) {
                    Text(
                        "Facture réelle : ${Money.ar(calc.total)}",
                        color = cs.onPrimary.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                Icons.Filled.Group, "Personnes", data.persons.size.toString(),
                cs.secondaryContainer, cs.onSecondaryContainer, Modifier.weight(1f)
            )
            StatTile(
                Icons.Filled.Devices, "Appareils", devices.toString(),
                cs.tertiaryContainer, cs.onTertiaryContainer, Modifier.weight(1f)
            )
            StatTile(
                Icons.Filled.Payments, "Ar / appareil",
                if (calc != null) Money.amount(calc.perDevice) else "—",
                cs.primaryContainer, cs.onPrimaryContainer, Modifier.weight(1f)
            )
        }

        if (calc == null) {
            AppCard(container = cs.tertiaryContainer, borderColor = cs.tertiaryContainer) {
                Text(
                    "Ajoutez des personnes (onglet Personnes) avec au moins un appareil au total " +
                        "et un montant valide pour lancer le calcul.",
                    color = cs.onTertiaryContainer
                )
            }
        }

        AppCard {
            SectionTitle("Informations de la facture", Icons.Filled.Description)
            Spacer(Modifier.size(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it },
                    label = { Text("Mois (ex. : Novembre 2026)") },
                    leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    isError = month.isBlank(),
                    singleLine = true,
                    shape = ButtonShape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = total,
                    onValueChange = { total = it },
                    label = { Text("Montant total de la facture") },
                    leadingIcon = { Icon(Icons.Filled.Bolt, contentDescription = null) },
                    suffix = { Text("Ar") },
                    isError = totalErr != null,
                    supportingText = totalErr?.let { { Text(it) } },
                    singleLine = true,
                    shape = ButtonShape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fee,
                    onValueChange = { fee = it },
                    label = { Text("Frais fixes par personne") },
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
        }

        AppButton("Générer les factures PDF", Icons.Filled.PictureAsPdf, { goTo(3) }, enabled = calc != null)
        AppButton("Gérer les personnes", Icons.Filled.Group, { goTo(1) }, outlined = true)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton(
                "Archiver", Icons.Filled.Save, { vm.saveToHistory() },
                modifier = Modifier.weight(1f), enabled = calc != null, outlined = true
            )
            AppButton(
                "Nouvelle", Icons.Filled.RestartAlt, { confirmNew = true },
                modifier = Modifier.weight(1f), outlined = true
            )
        }
    }

    if (confirmNew) {
        ConfirmDialog(
            title = "Nouvelle facture ?",
            text = "Le mois sera mis à jour et le montant remis à 0. Les personnes sont conservées. " +
                "Pensez à archiver la facture actuelle dans l'historique avant.",
            confirmLabel = "Continuer",
            onConfirm = { confirmNew = false; vm.newBill() },
            onDismiss = { confirmNew = false }
        )
    }
}
