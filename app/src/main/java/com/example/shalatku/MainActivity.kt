package com.example.shalatku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shalatku.ui.theme.ShalatkuTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShalatkuTheme {
                ShalatkuApp()
            }
        }
    }
}

@Composable
fun ShalatkuApp(viewModel: SalatkuViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // UI-only state stays here (M12 rule 4).
    var selected by rememberSaveable { mutableIntStateOf(0) }

    val currentPrayers = if (uiState.prayerTimes is PrayerTimesUiState.Success) {
        (uiState.prayerTimes as PrayerTimesUiState.Success).times
    } else {
        samplePrayers
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selected == 0,
                    onClick = { selected = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selected == 1,
                    onClick = { selected = 1 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                    label = { Text("Tracker") }
                )
                NavigationBarItem(
                    selected = selected == 2,
                    onClick = { selected = 2 },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Tasbih") }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selected) {
            0 -> HomeScreen(
                prayerTimes = uiState.prayerTimes,
                onRefreshPrayerTimes = viewModel::loadPrayerTimes,
                selectedDay = uiState.selectedDay,
                onSelectDay = viewModel::selectDay,
                modifier = contentModifier
            )
            1 -> TrackerTabWithDetail(
                viewModel = viewModel,
                uiState = uiState,
                modifier = contentModifier
            )
            2 -> TasbihScreen(
                count = uiState.tasbihCount,
                rounds = uiState.completedRounds,
                roundSize = uiState.roundSize,
                onIncrement = viewModel::incrementTasbih,
                onReset = viewModel::resetTasbih,
                onSetRoundSize = viewModel::setRound,
                modifier = contentModifier
            )
        }
    }
}

@Composable
fun TrackerTabWithDetail(
    viewModel: SalatkuViewModel,
    uiState: SalatkuUiState,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val currentPrayers = if (uiState.prayerTimes is PrayerTimesUiState.Success) {
        uiState.prayerTimes.times
    } else {
        samplePrayers
    }
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier) {
        composable<Home> {
            TrackerScreen(
                prayers = currentPrayers,
                donePrayers = uiState.donePrayers,
                doneCount = uiState.doneCount,
                onToggle = viewModel::togglePrayer,
                onClear = viewModel::clearPrayers,
                onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) },
                modifier = Modifier
            )
        }
        composable<PrayerDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<PrayerDetail>()
            PrayerDetailScreen(
                prayer = getPrayerByName(uiState, route.name),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

fun getPrayerByName(uiState: SalatkuUiState, name: String): Prayer? {
    val currentPrayers = if (uiState.prayerTimes is PrayerTimesUiState.Success) {
        uiState.prayerTimes.times
    } else {
        samplePrayers
    }
    return currentPrayers.find { it.name == name }
}