package com.mindmatrix.kreedaprerana.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import com.mindmatrix.kreedaprerana.data.KreedaDatabase
import kotlinx.coroutines.tasks.await

class FirebaseSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dao = KreedaDatabase.get(applicationContext).dao()
        val firestore = FirebaseFirestore.getInstance()

        return try {
            val athletes = dao.unsyncedAthletes()
            athletes.forEach { athlete ->
                firestore.collection("athletes")
                    .document(athlete.athleteId)
                    .set(athlete)
                    .await()
            }
            if (athletes.isNotEmpty()) dao.markAthletesSynced(athletes.map { it.athleteId })

            val trials = dao.unsyncedTrials()
            trials.forEach { trial ->
                firestore.collection("trials")
                    .document(trial.trialId)
                    .set(trial)
                    .await()
            }
            if (trials.isNotEmpty()) dao.markTrialsSynced(trials.map { it.trialId })

            val badges = dao.unsyncedBadges()
            badges.forEach { badge ->
                firestore.collection("badges")
                    .document(badge.badgeId)
                    .set(badge)
                    .await()
            }
            if (badges.isNotEmpty()) dao.markBadgesSynced(badges.map { it.badgeId })

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
