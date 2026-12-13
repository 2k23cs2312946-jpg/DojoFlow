package com.dojoflow.app

import android.app.Application
import com.dojoflow.app.data.local.DojoDatabase
import com.dojoflow.app.data.repository.DojoRepository
import com.dojoflow.app.data.repository.PhotoStorageHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DojoFlowApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { DojoDatabase.getInstance(this) }
    val repository by lazy {
        DojoRepository(
            database.exerciseDao(),
            database.routineDao(),
            database.workoutLogDao()
        )
    }
    val photoStorage by lazy { PhotoStorageHelper(this) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
