package com.example.shalatku

//import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TrackerScreen(
    prayers: List<Prayer>,
    donePrayers: List<String>,
    doneCount: Int,
    onToggle: (String) -> Unit,
    onClear: () -> Unit,
    onPrayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
//    Column(modifier.padding(16.dp)) {
//        Text("Prayer Tracker", style = MaterialTheme.typography.headlineMedium)
//        Text(
//            "${donePrayers.size} of ${prayers.size} prayers done today",
//            style = MaterialTheme.typography.bodyLarge
//        )
//        Spacer(Modifier.height(16.dp))
//        prayers.forEach { prayer ->
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Checkbox(
//                    checked = prayer.name in donePrayers,
//                    onCheckedChange = { onToggle(prayer.name) }
//                )
//                Text(prayer.name, style = MaterialTheme.typography.titleMedium)
//            }
//        }
//        Spacer(Modifier.height(24.dp))
//        Button(onClick = onClear) {
//            Text("Clear all")
//        }
//    }
    LazyColumn(modifier = modifier.padding(16.dp)) {
        item{
            Text("Prayer Tracker", style = MaterialTheme.typography.headlineMedium)
            Text(
                "$doneCount of ${prayers.size} prayers done today",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(16.dp))
        }
        items(prayers){ prayer ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable{ onPrayerClick(prayer.name) }
            ) {
                Checkbox(
                    checked = prayer.name in donePrayers,
                    onCheckedChange = { onToggle(prayer.name) }
                )
                Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            }
        }
        item {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onClear) {
                Text("Clear all")
            }
        }
    }
}