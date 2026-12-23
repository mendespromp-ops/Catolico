package com.example

import android.app.Application
import com.example.data.local.LiturgiaDatabase
import com.example.data.preferences.PreferenciasRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.LiturgiaRepository
import com.example.worker.PrefetchLiturgiaWorker

class LiturgiaApplication : Application() {

    lateinit var liturgiaRepository: LiturgiaRepository
        private set

    lateinit var preferenciasRepository: PreferenciasRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = LiturgiaDatabase.getInstance(this)
        liturgiaRepository = LiturgiaRepository(
            dao = database.liturgiaDao(),
            api = NetworkModule.apiService
        )
        preferenciasRepository = PreferenciasRepository(this)
        PrefetchLiturgiaWorker.agendar(this, ativo = true)
    }
}
