package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppointmentEntity
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.ClientEntity
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity

@Database(
    entities = [
        ArtistProfileEntity::class,
        ServiceEntity::class,
        ClientEntity::class,
        AppointmentEntity::class,
        BlockedSlotEntity::class,
        NeighborhoodFeeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MakeAgendaDatabase : RoomDatabase() {
    abstract fun dao(): MakeAgendaDao

    companion object {
        @Volatile
        private var INSTANCE: MakeAgendaDatabase? = null

        fun getInstance(context: Context): MakeAgendaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MakeAgendaDatabase::class.java,
                    "makeagenda_pro.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
