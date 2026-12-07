package com.example.smartvolt.model.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartvolt.model.local.dao.MarcaDao
import com.example.smartvolt.model.local.entity.MarcaEntity

@Database(entities = [MarcaEntity::class], version = 2, exportSchema = false)
abstract class SmartVoltDatabase : RoomDatabase() {

    abstract fun marcaDao(): MarcaDao

    companion object {
        @Volatile
        private var INSTANCIA: SmartVoltDatabase? = null

        fun getInstance(context: Context): SmartVoltDatabase {
            return INSTANCIA ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    SmartVoltDatabase::class.java,
                    "smartvolt.db"
                ).addMigrations(MIGRATION_1_2)
                    .build().also { INSTANCIA = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE marcas ADD COLUMN latitud REAL")
                db.execSQL("ALTER TABLE marcas ADD COLUMN longitud REAL")
                db.execSQL("ALTER TABLE marcas ADD COLUMN precisionMetros REAL")
                db.execSQL("ALTER TABLE marcas ADD COLUMN esSimulada INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}