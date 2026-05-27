package com.yakshagana.loka.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    // State to hold our live Firebase data
    var todaysShows by remember { mutableStateOf<List<Performance>>(emptyList()) }
    var isLoading by remember { mutableStateOf(value = true) }
    val scope = rememberCoroutineScope()

    // Fetch data from Firebase exactly once when the screen loads
    LaunchedEffect(key1 = Unit) {
        // Grab the system date and format it to match your Firebase string exactly
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val todayString = dateFormat.format(java.util.Date())

        val db = FirebaseFirestore.getInstance()

        // Ask Firebase ONLY for shows where the "date" field matches today
        db.collection("performances")
            .whereEqualTo("date", todayString)
            .get()
            .addOnSuccessListener { result ->
                val showsList = mutableListOf<Performance>()
                for (document in result) {
                    val show = document.toObject(Performance::class.java)
                    if (show != null) {
                        showsList.add(show)
                    }
                }
                todaysShows = showsList
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Tonight's Shows", color = YakshaGold, fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YakshaRed)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            // Show a loading spinner while fetching data
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YakshaRed)
            }
        } else if (todaysShows.isEmpty()) {
            // Show a message if there are no shows in the database
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No shows scheduled for tonight.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(todaysShows) { show ->
                    PerformanceCard(show)
                }
            }
        }
    }
}