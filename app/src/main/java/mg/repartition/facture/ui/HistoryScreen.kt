package mg.repartition.facture.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mg.repartition.facture.AppViewModel
import mg.repartition.facture.data.BillData
import mg.repartition.facture.data.BillEntity
import mg.repartition.facture.logic.calc
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(vm: AppViewModel, goToPdf: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val history by vm.history.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<Long?>(null) }
    var deleting by remember { mutableStateOf<BillEntity?>(null) }
    val filtered = history.filter { it.month.contains(query.trim(), ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader("Historique", "${history.size} répartition(s) archivée(s)", Icons.Filled.History)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Rechercher par mois") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = ButtonShape,
            modifier = Modifier.fillMaxWidth()
        )
        if (filtered.isEmpty()) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconBadge(Icons.Filled.History, size = 72.dp)
                Spacer(Modifier.size(12.dp))
                Text(
                    if (history.isEmpty()) "Aucune répartition archivée" else "Aucun résultat pour ce mois",
                    style = MaterialTheme.typography.titleMedium
                )
                if (history.isEmpty()) {
                    Text("Utilisez « Archiver » depuis l'accueil.", color = cs.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { bill ->
                    HistoryCard(
                        vm = vm,
                        bill = bill,
                        isExpanded = expanded == bill.id,
                        onToggle = { expanded = if (expanded == bill.id) null else bill.id },
                        onPdf = { vm.openForPdf(bill.id); goToPdf() },
                        onDelete = { deleting = bill }
                    )
                }
            }
        }
    }

    deleting?.let { b ->
        ConfirmDialog(
            title = "Supprimer « ${b.month} » ?",
            text = "Cette répartition sera définitivement supprimée de l'historique.",
            confirmLabel = "Supprimer",
            onConfirm = { vm.deleteHistory(b.id); if (expanded == b.id) expanded = null; deleting = null },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun HistoryCard(
    vm: AppViewModel,
    bill: BillEntity,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onPdf: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(bill.createdAt))
    AppCard(Modifier.clickable(onClick = onToggle)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                Icons.Filled.CalendarMonth,
                container = cs.secondaryContainer,
                tint = cs.onSecondaryContainer
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(bill.month, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                Text("Archivée le $date", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(
                if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = cs.onSurfaceVariant
            )
        }
        if (isExpanded) {
            Spacer(Modifier.size(12.dp))
            val data by produceState<BillData?>(null, bill.id) { value = vm.loadData(bill.id) }
            val calc = data?.calc()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (calc != null) {
                    CalcDetails(calc)
                    AppCard(padding = 0.dp) { ResultTable(calc) }
                } else if (data != null) {
                    Text("Calcul impossible pour cette ancienne facture.")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        "Regénérer PDF", Icons.Filled.PictureAsPdf, onPdf,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        "Supprimer", Icons.Filled.Delete, onDelete,
                        modifier = Modifier.weight(1f), outlined = true
                    )
                }
            }
        }
    }
}
