package com.mindmatrix.kreedaprerana

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mindmatrix.kreedaprerana.sync.FirebaseSyncWorker
import java.util.concurrent.TimeUnit

class KreedaPreranaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val syncRequest = PeriodicWorkRequestBuilder<FirebaseSyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "firebase-sync",
            ExistingPeriodicWorkPolicy.UPDATE,
            syncRequest
        )
    }
}
