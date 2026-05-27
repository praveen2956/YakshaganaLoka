package com.yakshagana.loka.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import com.google.firebase.firestore.FirebaseFirestore
import com.yakshagana.loka.model.Performance
import com.yakshagana.loka.ui.theme.YakshaGold
import com.yakshagana.loka.ui.theme.YakshaRed
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen() {
    val context = LocalContext.current
    var performances by remember { mutableStateOf<List<Performance>>(emptyList()) }
    
    // Initialize Osmdroid Configuration
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osm", 0))
        Configuration.getInstance().userAgentValue = context.packageName
        
        val db = FirebaseFirestore.getInstance()
        db.collection("performances")
            .get()
            .addOnSuccessListener { result ->
                performances = result.mapNotNull { it.toObject(Performance::class.java) }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Map (OSM)", color = YakshaGold, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = YakshaRed)
            )
        }
    ) { paddingValues ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(8.5)
                    controller.setCenter(GeoPoint(13.3409, 74.7421)) // Coastal Karnataka
                }
            },
            update = { mapView ->
                // Clear existing markers to avoid duplication
                mapView.overlays.clear()
                
                performances.forEach { perf ->
                    val marker = Marker(mapView)
                    marker.position = GeoPoint(perf.latitude, perf.longitude)
                    marker.title = perf.melaId
                    marker.snippet = "${perf.locationName} - ${perf.time}"
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )
    }
}
