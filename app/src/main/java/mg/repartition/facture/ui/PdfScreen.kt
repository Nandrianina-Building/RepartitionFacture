package mg.repartition.facture.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.repartition.facture.AppViewModel
import mg.repartition.facture.logic.calc
import mg.repartition.facture.pdf.CsvExport
import mg.repartition.facture.pdf.PdfActions
import mg.repartition.facture.pdf.PdfFormat
import java.io.File

private fun safeName(s: String) = s.replace(Regex("[^\\p{L}\\p{N}]+"), "_").trim('_')

@Composable
fun PdfScreen(vm: AppViewModel) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val data by vm.exportData.collectAsStateWithLifecycle()
    val selected by vm.selectedId.collectAsStateWithLifecycle()
    val pdfRaw by vm.pdfState.collectAsStateWithLifecycle()
    val format by vm.format.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()

    val calc = data?.calc()
    val pdf = pdfRaw?.takeIf { it.source == data } // masqué si les données ont changé depuis
    val baseName = safeName(data?.bill?.month ?: "factures")

    var pendingPdfPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCsvPath by rememberSaveable { mutableStateOf<String?>(null) }

    fun copyAsync(path: String?, uri: android.net.Uri?) {
        if (path == null || uri == null) return
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching { PdfActions.copyTo(ctx, File(path), uri) }.isSuccess
            }
            vm.message(if (ok) "Fichier enregistré" else "Échec de l'enregistrement")
        }
    }

    val pdfSaver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> copyAsync(pendingPdfPath, uri) }
    val csvSaver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> copyAsync(pendingCsvPath, uri) }

    fun withCsv(action: (File) -> Unit) {
        val d = data ?: return
        val c = d.calc() ?: return
        scope.launch {
            val f = withContext(Dispatchers.IO) {
                File(PdfActions.exportDir(ctx), "repartition_$baseName.csv").also {
                    CsvExport.write(it, d.bill.month, c, vm.today())
                }
            }
            action(f)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Factures PDF", data?.bill?.month, Icons.Filled.PictureAsPdf)

        if (selected != null && data != null) {
            AppCard(container = cs.tertiaryContainer, borderColor = cs.tertiaryContainer, padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = cs.onTertiaryContainer)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Source : historique – ${data!!.bill.month}",
                        color = cs.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { vm.backToDraft() }) { Text("Facture actuelle") }
                }
            }
        }

        if (calc == null) {
            AppCard(container = cs.errorContainer, borderColor = cs.errorContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = cs.onErrorContainer)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Calcul impossible : vérifiez le montant et que le nombre total d'appareils est supérieur à zéro.",
                        color = cs.onErrorContainer
                    )
                }
            }
        } else {
            Text(
                "${calc.rows.size} facture(s) · une par personne, regroupées dans un seul PDF A4.",
                color = cs.onSurfaceVariant
            )
        }

        SectionTitle("Mise en page", Icons.Filled.Description)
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

        AppButton(
            "Générer les factures PDF", Icons.Filled.PictureAsPdf,
            { vm.generatePdf() }, enabled = calc != null && !busy
        )
        if (busy) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))

        if (pdf != null) {
            AppCard {
                SectionTitle("PDF prêt · ${pdf.pageCount} page(s) A4", Icons.Filled.PictureAsPdf)
                Spacer(Modifier.padding(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton("Enregistrer dans le téléphone", Icons.Filled.Save, {
                        pendingPdfPath = pdf.file.absolutePath
                        pdfSaver.launch("Factures_$baseName.pdf")
                    })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppButton(
                            "Partager", Icons.Filled.Share,
                            { PdfActions.share(ctx, pdf.file, "application/pdf", "Factures $baseName") },
                            modifier = Modifier.weight(1f), outlined = true
                        )
                        AppButton(
                            "Imprimer", Icons.Filled.Print,
                            { PdfActions.print(ctx, pdf.file, "Factures_$baseName") },
                            modifier = Modifier.weight(1f), outlined = true
                        )
                    }
                }
            }

            SectionTitle("Aperçu", Icons.Filled.Visibility)
            pdf.pages.forEachIndexed { i, bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Page ${i + 1}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, cs.outline), CardShape)
                )
                Text(
                    "Page ${i + 1} / ${pdf.pageCount}",
                    color = cs.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        AppCard {
            SectionTitle("Export CSV", Icons.Filled.TableChart)
            Spacer(Modifier.padding(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    "Enregistrer", Icons.Filled.FileDownload,
                    {
                        withCsv { f ->
                            pendingCsvPath = f.absolutePath
                            csvSaver.launch("Repartition_$baseName.csv")
                        }
                    },
                    modifier = Modifier.weight(1f), enabled = calc != null, outlined = true
                )
                AppButton(
                    "Partager", Icons.Filled.Share,
                    { withCsv { f -> PdfActions.share(ctx, f, "text/csv", "Répartition $baseName") } },
                    modifier = Modifier.weight(1f), enabled = calc != null, outlined = true
                )
            }
        }
    }
}
