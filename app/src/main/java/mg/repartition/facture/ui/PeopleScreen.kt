package mg.repartition.facture.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import mg.repartition.facture.AppViewModel
import mg.repartition.facture.data.BillData
import mg.repartition.facture.data.PersonEntity

@Composable
fun PeopleScreen(vm: AppViewModel, data: BillData?) {
    if (data == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val cs = MaterialTheme.colorScheme
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PersonEntity?>(null) }
    var deleting by remember { mutableStateOf<PersonEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader(
            "Personnes",
            "${data.persons.size} personne(s) · ${data.persons.sumOf { it.devices }} appareil(s)",
            Icons.Filled.Group
        )

        if (data.persons.isEmpty()) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconBadge(Icons.Filled.PersonAdd, size = 72.dp)
                Spacer(Modifier.size(12.dp))
                Text("Aucune personne", style = MaterialTheme.typography.titleMedium)
                Text("Ajoutez la première personne pour commencer.", color = cs.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(data.persons, key = { _, p -> p.id }) { index, p ->
                    val (bg, fg) = when (index % 3) {
                        0 -> cs.primaryContainer to cs.onPrimaryContainer
                        1 -> cs.secondaryContainer to cs.onSecondaryContainer
                        else -> cs.tertiaryContainer to cs.onTertiaryContainer
                    }
                    AppCard(padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(44.dp).clip(CircleShape).background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    p.name.trim().take(1).uppercase(),
                                    color = fg,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Devices, contentDescription = null,
                                        tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${p.devices} appareil(s)", color = cs.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { editing = p }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Modifier ${p.name}", tint = cs.primary)
                            }
                            IconButton(onClick = { deleting = p }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Supprimer ${p.name}", tint = cs.error)
                            }
                        }
                    }
                }
            }
        }

        AppButton("Ajouter une personne", Icons.Filled.Add, { showAdd = true })
    }

    if (showAdd) {
        PersonDialog(
            title = "Ajouter une personne",
            initial = null,
            onDismiss = { showAdd = false },
            onConfirm = { name, devices -> vm.addPerson(name, devices); showAdd = false }
        )
    }
    editing?.let { p ->
        PersonDialog(
            title = "Modifier",
            initial = p,
            onDismiss = { editing = null },
            onConfirm = { name, devices -> vm.updatePerson(p, name, devices); editing = null }
        )
    }
    deleting?.let { p ->
        ConfirmDialog(
            title = "Supprimer ${p.name} ?",
            text = "Cette personne sera définitivement retirée de la facture en cours.",
            confirmLabel = "Supprimer",
            onConfirm = { vm.deletePerson(p); deleting = null },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
fun PersonDialog(
    title: String,
    initial: PersonEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var devices by remember { mutableStateOf(initial?.devices?.toString() ?: "1") }
    val devicesInt = devices.toIntOrNull()
    val valid = name.isNotBlank() && devicesInt != null && devicesInt >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    isError = name.isBlank(),
                    shape = ButtonShape
                )
                OutlinedTextField(
                    value = devices,
                    onValueChange = { devices = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Appareils (0 autorisé)") },
                    leadingIcon = { Icon(Icons.Filled.Devices, contentDescription = null) },
                    singleLine = true,
                    isError = devicesInt == null,
                    shape = ButtonShape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim(), devicesInt ?: 0) },
                enabled = valid
            ) { Text("Valider") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
