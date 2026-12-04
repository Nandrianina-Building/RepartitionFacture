package mg.repartition.facture.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mg.repartition.facture.data.BillData
import mg.repartition.facture.logic.CalcResult
import mg.repartition.facture.logic.Money
import mg.repartition.facture.logic.calc

@Composable
fun ResultsScreen(data: BillData?) {
    val cs = MaterialTheme.colorScheme
    val calc = data?.calc()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Résultats", data?.bill?.month, Icons.Filled.Calculate)
        if (data == null || calc == null) {
            AppCard(container = cs.tertiaryContainer, borderColor = cs.tertiaryContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = cs.onTertiaryContainer)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Calcul impossible : renseignez un montant valide et au moins une personne " +
                            "avec un nombre d'appareils supérieur à zéro.",
                        color = cs.onTertiaryContainer
                    )
                }
            }
        } else {
            CalcDetails(calc)

            SectionTitle("Montant à payer par personne", Icons.Filled.Person)
            calc.rows.forEachIndexed { index, r ->
                val (bg, fg) = when (index % 3) {
                    0 -> cs.primaryContainer to cs.onPrimaryContainer
                    1 -> cs.secondaryContainer to cs.onSecondaryContainer
                    else -> cs.tertiaryContainer to cs.onTertiaryContainer
                }
                AppCard(padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(r.name.trim().take(1).uppercase(), color = fg, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(
                                "${r.devices} × ${Money.ar(calc.perDevice)} + ${Money.ar(r.fixedFee)}",
                                color = cs.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                            Text(
                                "Brut ${Money.ar(r.gross)}",
                                color = cs.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            Money.ar(r.rounded),
                            color = cs.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            SectionTitle("Tableau détaillé", Icons.Filled.TableChart)
            AppCard(padding = 0.dp) { ResultTable(calc) }
        }
    }
}

@Composable
fun CalcDetails(calc: CalcResult) {
    AppCard {
        SectionTitle("Détails du calcul", Icons.Filled.Calculate)
        Spacer(Modifier.size(6.dp))
        InfoRow("Montant total", Money.ar(calc.total))
        InfoRow("Nombre total d'appareils", calc.totalDevices.toString())
        InfoRow("Coût par appareil", Money.ar(calc.perDevice))
        InfoRow("Frais fixes par personne", Money.ar(calc.fixedFee))
        InfoRow("Total à collecter", Money.ar(calc.grandTotal), bold = true)
        Text(
            "Montant final = total brut arrondi à la centaine supérieure.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }
}
