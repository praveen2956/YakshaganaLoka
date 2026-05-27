package com.yakshagana.loka.utils

import com.google.firebase.firestore.FirebaseFirestore
import com.yakshagana.loka.model.Artist
import com.yakshagana.loka.model.AudioClip
import com.yakshagana.loka.model.Performance
import java.text.SimpleDateFormat
import java.util.*

object DataSeeder {
    fun seedData() {
        val db = FirebaseFirestore.getInstance()
        seedArtists(db)
        seedPerformances(db)
        seedAudioClips(db)
    }

    private fun seedArtists(db: FirebaseFirestore) {
        val artists = listOf(
            Artist(
                id = "artist1",
                name = "Keremane Shivananda Hegde",
                specialization = "Mummela / Director",
                biography = "A renowned Yakshagana artist and director of Idagunji Mahaganapati Yakshagana Mandali.",
                imageUrl = ""
            ),
            Artist(
                id = "artist2",
                name = "Mantapa Prabhakara Upadhya",
                specialization = "Bhagavatha",
                biography = "An acclaimed Bhagavatha known for his unique style and musical depth.",
                imageUrl = ""
            ),
            Artist(
                id = "artist3",
                name = "Kondadakuli Ramachandra Hegde",
                specialization = "Arthadhari / Mummela",
                biography = "Expert in both dialogue (Artha) and performance, famous for his roles in Talamaddale.",
                imageUrl = ""
            ),
            Artist(
                id = "artist4",
                name = "Vidyadhara Jalavalli",
                specialization = "Mummela (Female Roles)",
                biography = "Specialist in female roles (Stree Vesha) in Yakshagana.",
                imageUrl = ""
            )
        )

        for (artist in artists) {
            db.collection("artists").document(artist.id).set(artist)
        }
    }

    private fun seedPerformances(db: FirebaseFirestore) {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        val melas = listOf("Saligrama Mela", "Mandarthi Mela", "Perdoor Mela", "Dharmasthala Mela")
        val locations = listOf("Udupi Sri Krishna Mutt", "Saligrama Temple", "Mandarthi Temple", "Kundapura")
        
        // Base coordinates for coastal Karnataka (Udupi/Mangalore area)
        val baseLat = 13.3409
        val baseLng = 74.7421

        // Seed shows for the next 7 days
        for (i in 0 until 7) {
            val dateStr = sdf.format(cal.time)
            val perf = Performance(
                id = UUID.randomUUID().toString(),
                melaId = melas[i % melas.size],
                date = dateStr,
                time = "9:30 PM",
                locationName = locations[i % locations.size],
                // Add some variation so markers don't overlap exactly
                latitude = baseLat + (i * 0.05),
                longitude = baseLng + ((i % 2) * 0.05)
            )
            db.collection("performances").document(perf.id).set(perf)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    private fun seedAudioClips(db: FirebaseFirestore) {
        val clips = listOf(
            AudioClip(
                id = "audio1",
                title = "Bheeshma Vijaya - Talamaddale",
                artistName = "Mantapa Prabhakara Upadhya",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                duration = "15:45"
            ),
            AudioClip(
                id = "audio2",
                title = "Bali Moksha - Highlight",
                artistName = "Kondadakuli Ramachandra Hegde",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                duration = "08:20"
            ),
            AudioClip(
                id = "audio3",
                title = "Sudhanva Moksha - Full",
                artistName = "Various Artists",
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                duration = "45:00"
            )
        )

        for (clip in clips) {
            db.collection("audio_clips").document(clip.id).set(clip)
        }
    }
}
