package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.example.data.UnicaveDatabase
import com.example.data.UnicaveRepository
import com.example.ui.UnicaveApp
import com.example.ui.UnicaveViewModel

class MainActivity : ComponentActivity() {
    private lateinit var database: UnicaveDatabase
    private lateinit var repository: UnicaveRepository
    private lateinit var viewModel: UnicaveViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        
        // Enable edge-to-edge full screen experience as requested by UI design guidelines
        enableEdgeToEdge();

        // Instantiate local database builder with automatic migration fallback
        database = Room.databaseBuilder(
            applicationContext,
            UnicaveDatabase::class.java,
            "unicave_room_fortress.db"
        ).fallbackToDestructiveMigration().build()

        val dao = database.dao()
        repository = UnicaveRepository(dao)
        viewModel = UnicaveViewModel(repository)

        setContent {
            UnicaveApp(viewModel = viewModel)
        }
    }
}
