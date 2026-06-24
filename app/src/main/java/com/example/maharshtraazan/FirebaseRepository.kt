package com.example.maharshtraazan

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firebase-based data access: Auth + Firestore for prayer times
 * Collection: prayer_times
 * Document fields per prayer: name (String), prayer_time (String), iqamah_time (String)
 */
class FirebaseRepository {

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val db: FirebaseFirestore by lazy { Firebase.firestore }

    data class PrayerDoc(val name: String = "", val prayer_time: String = "", val iqamah_time: String = "")

    suspend fun signInImam(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun observePrayerTimes(): Flow<List<PrayerDoc>> = callbackFlow {
        val ref = db.collection("prayer_times")
        val registration = ref.addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { d ->
                val name = d.id
                val pt = d.getString("prayer_time") ?: ""
                val iq = d.getString("iqamah_time") ?: ""
                PrayerDoc(name, pt, iq)
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    suspend fun fetchPrayerTimesOnce(): List<PrayerDoc> {
        val snap = db.collection("prayer_times").get().await()
        return snap.documents.map { d ->
            val name = d.id
            val pt = d.getString("prayer_time") ?: ""
            val iq = d.getString("iqamah_time") ?: ""
            PrayerDoc(name, pt, iq)
        }
    }

    suspend fun updatePrayerTime(name: String, newPrayerTime: String, newIqamahTime: String) {
        val docId = name.lowercase()
        val ref = db.collection("prayer_times").document(docId)
        ref.set(
            mapOf(
                "prayer_time" to newPrayerTime,
                "iqamah_time" to newIqamahTime
            ),
            com.google.firebase.firestore.SetOptions.merge()
        ).await()
    }

    suspend fun updateAll(times: PrayerTimes) {
        // Map PrayerTimes to lowercase document IDs
        val pairs = listOf(
            "fajr" to (times.fajr to times.fajrIqamah),
            "dhur" to (times.dhur to times.dhurIqamah),
            "asr" to (times.asr to times.asrIqamah),
            "maghrib" to (times.maghrib to times.maghribIqamah),
            "isha" to (times.isha to times.ishaIqamah),
            "jumaa" to (times.jumaa to times.jumaaIqamah)
        )
        for ((name, pair) in pairs) {
            updatePrayerTime(name, pair.first, pair.second)
        }
    }
}

