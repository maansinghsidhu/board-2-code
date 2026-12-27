package com.northfield.board2code

import android.app.Application
import androidx.room.Room
import com.northfield.board2code.data.billing.BillingRepository
import com.northfield.board2code.data.cloud.CloudSyncRepository
import com.northfield.board2code.data.cloud.FirebaseDiagramAiService
import com.northfield.board2code.data.export.BoardExportManager
import com.northfield.board2code.data.local.BoardDatabase
import com.northfield.board2code.data.local.PreferencesStore
import com.northfield.board2code.data.vision.WhiteboardBitmapPipeline

class Board2CodeApplication : Application() {
    val preferencesStore: PreferencesStore by lazy {
        PreferencesStore(this)
    }

    val database: BoardDatabase by lazy {
        Room.databaseBuilder(
            this,
            BoardDatabase::class.java,
            "board2code.db",
        ).build()
    }

    val visionPipeline: WhiteboardBitmapPipeline by lazy {
        WhiteboardBitmapPipeline(this)
    }

    val billingRepository: BillingRepository by lazy {
        BillingRepository(this, preferencesStore)
    }

    val aiService: FirebaseDiagramAiService by lazy {
        FirebaseDiagramAiService(this)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, database.boardDao())
    }

    val exportManager: BoardExportManager by lazy {
        BoardExportManager(this)
    }
}
