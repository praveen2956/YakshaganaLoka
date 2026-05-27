package com.yakshagana.loka.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.yakshagana.loka.model.Performance
import com.yakshagana.loka.ui.components.PerformanceCard
import com.yakshagana.loka.ui.theme.YakshaGold
import com.yakshagana.loka.ui.theme.YakshaRed
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen() {
    var selectedDate by remember { mutableStateOf(Calendar.getInstance().apply { 
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time) }
    var schedules by remember { mutableStateOf<List<Performance>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    LaunchedEffect(selectedDate) {
        val db = FirebaseFirestore.getInstance()
        val dateString = sdf.format(selectedDate)
        db.collection("performances")
            .whereEqualTo("date", dateString)
            .get()
            .addOnSuccessListener { result ->
                schedules = result.mapNotNull { it.toObject(Performance::class.java) }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mela Schedule", color = YakshaGold, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YakshaRed)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = YakshaRed,
                contentColor = YakshaGold
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Performance")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            HorizontalCalendar(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )
            
            if (schedules.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No performances scheduled for this date.")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(schedules) { perf ->
                        PerformanceCard(perf)
                    }
                }
            }
        }

        if (showAddDialog) {
            AddPerformanceDialog(
                selectedDate = sdf.format(selectedDate),
                onDismiss = { showAddDialog = false },
                onSaved = {
                    showAddDialog = false
                    // Refresh data
                    selectedDate = Date(selectedDate.time) 
                }
            )
        }
    }
}

@Composable
fun AddPerformanceDialog(
    selectedDate: String,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    var melaId by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Performance for $selectedDate") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = melaId, onValueChange = { melaId = it }, label = { Text("Mela Name/ID") })
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") })
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 9:00 PM)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val db = FirebaseFirestore.getInstance()
                    val newPerf = Performance(
                        id = UUID.randomUUID().toString(),
                        melaId = melaId,
                        date = selectedDate,
                        time = time,
                        locationName = location,
                        latitude = 13.34, // Mock coords
                        longitude = 74.74
                    )
                    db.collection("performances").document(newPerf.id).set(newPerf)
                        .addOnSuccessListener { onSaved() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = YakshaRed)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun HorizontalCalendar(
    selectedDate: Date,
    onDateSelected: (Date) -> Unit
) {
    val dates = remember {
        val list = mutableListOf<Date>()
        val cal = Calendar.getInstance()
        for (i in 0..30) {
            list.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }
    
    val daySdf = SimpleDateFormat("EEE", Locale.getDefault())
    val dateSdf = SimpleDateFormat("d", Locale.getDefault())
    val monthSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates) { date ->
            val isSelected = monthSdf.format(date) == monthSdf.format(selectedDate)
            
            Surface(
                modifier = Modifier
                    .width(60.dp)
                    .clickable { onDateSelected(date) },
                shape = MaterialTheme.shapes.medium,
                color = if (isSelected) YakshaRed else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = daySdf.format(date), style = MaterialTheme.typography.labelSmall)
                    Text(text = dateSdf.format(date), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}