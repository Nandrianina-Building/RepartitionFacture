package mg.repartition.facture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import mg.repartition.facture.ui.AppTheme
import mg.repartition.facture.ui.HistoryScreen
import mg.repartition.facture.ui.HomeScreen
import mg.repartition.facture.ui.PdfScreen
import mg.repartition.facture.ui.PeopleScreen
import mg.repartition.facture.ui.ResultsScreen
import mg.repartition.facture.ui.SettingsScreen
import mg.repartition.facture.ui.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val mode by vm.themeMode.collectAsStateWithLifecycle()
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            AppTheme(dark) { AppRoot(vm) }
        }
    }
}

private class NavItem(val label: String, val filled: ImageVector, val outlined: ImageVector)

private val NAV = listOf(
    NavItem("Accueil", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem("Personnes", Icons.Filled.Group, Icons.Outlined.Group),
    NavItem("Résultats", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    NavItem("PDF", Icons.Filled.PictureAsPdf, Icons.Outlined.PictureAsPdf),
    NavItem("Historique", Icons.Filled.History, Icons.Outlined.History)
)
private const val SETTINGS_TAB = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: AppViewModel) {
    val cs = MaterialTheme.colorScheme
    var tab by rememberSaveable { mutableStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val draft by vm.draftData.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = cs.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (tab != SETTINGS_TAB) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = cs.tertiary, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            if (tab == SETTINGS_TAB) "Paramètres" else "Répartition Facture",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    if (tab == SETTINGS_TAB) {
                        IconButton(onClick = { tab = 0 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    }
                },
                actions = {
                    if (tab != SETTINGS_TAB) {
                        IconButton(onClick = { tab = SETTINGS_TAB }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Paramètres", tint = cs.onSurfaceVariant)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cs.background,
                    titleContentColor = cs.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = cs.surface) {
                NAV.forEachIndexed { i, item ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = {
                            // Depuis un autre onglet, le PDF repart de la facture en cours.
                            if (i == 3 && tab != 4 && tab != 3) vm.backToDraft()
                            tab = i
                        },
                        icon = {
                            Icon(if (tab == i) item.filled else item.outlined, contentDescription = item.label)
                        },
                        label = { Text(item.label, fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = cs.onPrimaryContainer,
                            selectedTextColor = cs.primary,
                            indicatorColor = cs.primaryContainer,
                            unselectedIconColor = cs.onSurfaceVariant,
                            unselectedTextColor = cs.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            when (tab) {
                0 -> HomeScreen(vm, draft, goTo = { if (it == 3) vm.backToDraft(); tab = it })
                1 -> PeopleScreen(vm, draft)
                2 -> ResultsScreen(draft)
                3 -> PdfScreen(vm)
                4 -> HistoryScreen(vm, goToPdf = { tab = 3 })
                SETTINGS_TAB -> SettingsScreen(vm)
            }
        }
    }
}
