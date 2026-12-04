package mg.repartition.facture

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import mg.repartition.facture.data.AppDatabase
import mg.repartition.facture.data.BillData
import mg.repartition.facture.data.BillEntity
import mg.repartition.facture.data.PersonEntity
import mg.repartition.facture.logic.calc
import mg.repartition.facture.pdf.InvoicePdf
import mg.repartition.facture.pdf.PdfActions
import mg.repartition.facture.pdf.PdfFormat
import mg.repartition.facture.ui.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfState(
    val file: File,
    val pages: List<Bitmap>,
    val pageCount: Int,
    val source: BillData
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx: Context = app
    private val dao = AppDatabase.get(app).dao()
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // ---- Préférences ----
    val format = MutableStateFlow(
        runCatching { PdfFormat.valueOf(prefs.getString("format", "COMPACT") ?: "COMPACT") }
            .getOrDefault(PdfFormat.COMPACT)
    )
    val defaultFee = MutableStateFlow(prefs.getString("fee", "500") ?: "500")

    fun setFormat(f: PdfFormat) {
        format.value = f
        prefs.edit().putString("format", f.name).apply()
    }

    fun setDefaultFee(v: String) {
        defaultFee.value = v
        prefs.edit().putString("fee", v).apply()
    }

    val themeMode = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", "SYSTEM") ?: "SYSTEM") }
            .getOrDefault(ThemeMode.SYSTEM)
    )

    fun setThemeMode(m: ThemeMode) {
        themeMode.value = m
        prefs.edit().putString("theme", m.name).apply()
    }

    // ---- Messages (snackbar) ----
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()
    fun message(s: String) {
        _messages.tryEmit(s)
    }

    // ---- Données ----
    private fun dataFlow(id: Long): Flow<BillData?> =
        combine(dao.observeBill(id), dao.observePersons(id)) { b, p ->
            if (b == null) null else BillData(b, p)
        }

    private val draftId: Flow<Long?> = dao.observeDraft().map { it?.id }.distinctUntilChanged()

    /** Facture en cours. */
    val draftData: StateFlow<BillData?> = draftId
        .flatMapLatest { id -> if (id == null) flowOf<BillData?>(null) else dataFlow(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val history: StateFlow<List<BillEntity>> = dao.observeHistory()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Id d'une facture de l'historique choisie pour regénérer un PDF ; null = facture en cours. */
    val selectedId = MutableStateFlow<Long?>(null)

    val exportData: StateFlow<BillData?> = combine(draftId, selectedId) { d, s -> s ?: d }
        .distinctUntilChanged()
        .flatMapLatest { id -> if (id == null) flowOf<BillData?>(null) else dataFlow(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val pdfState = MutableStateFlow<PdfState?>(null)
    val busy = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            if (dao.getDraft() == null) {
                dao.insertBill(
                    BillEntity(
                        month = monthLabel(),
                        total = "0",
                        fixedFee = defaultFee.value,
                        createdAt = System.currentTimeMillis(),
                        isDraft = true
                    )
                )
            }
        }
    }

    fun monthLabel(): String =
        SimpleDateFormat("MMMM yyyy", Locale.FRENCH).format(Date())
            .replaceFirstChar { it.uppercase() }

    fun today(): String = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())

    // ---- Facture en cours ----
    fun updateDraft(month: String, total: String, fee: String) {
        viewModelScope.launch {
            val d = dao.getDraft() ?: return@launch
            if (d.month != month || d.total != total || d.fixedFee != fee) {
                dao.updateBill(d.copy(month = month, total = total, fixedFee = fee))
            }
        }
    }

    fun addPerson(name: String, devices: Int) {
        val id = draftData.value?.bill?.id ?: return
        viewModelScope.launch { dao.insertPerson(PersonEntity(billId = id, name = name, devices = devices)) }
    }

    fun updatePerson(p: PersonEntity, name: String, devices: Int) {
        viewModelScope.launch { dao.updatePerson(p.copy(name = name, devices = devices)) }
    }

    fun deletePerson(p: PersonEntity) {
        viewModelScope.launch { dao.deletePerson(p) }
    }

    fun saveToHistory() {
        val d = draftData.value ?: return
        viewModelScope.launch {
            dao.snapshot(d.bill, d.persons)
            message("Répartition enregistrée dans l'historique")
        }
    }

    /** Nouvelle facture : mois courant, montant remis à 0, personnes conservées. */
    fun newBill() {
        viewModelScope.launch {
            val d = dao.getDraft() ?: return@launch
            dao.updateBill(
                d.copy(month = monthLabel(), total = "0", createdAt = System.currentTimeMillis())
            )
            message("Nouvelle facture créée (personnes conservées)")
        }
    }

    // ---- Historique ----
    suspend fun loadData(id: Long): BillData? {
        val b = dao.getBill(id) ?: return null
        return BillData(b, dao.getPersons(id))
    }

    fun deleteHistory(id: Long) {
        viewModelScope.launch {
            dao.deleteBillFully(id)
            if (selectedId.value == id) selectedId.value = null
            message("Facture supprimée de l'historique")
        }
    }

    fun openForPdf(id: Long) {
        selectedId.value = id
    }

    fun backToDraft() {
        selectedId.value = null
    }

    // ---- PDF ----
    fun generatePdf() {
        val d = exportData.value ?: return
        val calc = d.calc()
        if (calc == null) {
            message("Impossible de calculer : vérifiez le montant et le nombre d'appareils (> 0)")
            return
        }
        viewModelScope.launch {
            busy.value = true
            try {
                val state = withContext(Dispatchers.IO) {
                    val dir = PdfActions.exportDir(ctx)
                    dir.listFiles()?.forEach { it.delete() }
                    val f = File(dir, "factures_${System.currentTimeMillis()}.pdf")
                    val pages = InvoicePdf.generate(f, d.bill.month, calc, format.value, today())
                    PdfState(f, PdfActions.renderPages(f, 900), pages, d)
                }
                pdfState.value = state
            } catch (e: Exception) {
                message("Erreur lors de la génération du PDF : ${e.message}")
            } finally {
                busy.value = false
            }
        }
    }
}
