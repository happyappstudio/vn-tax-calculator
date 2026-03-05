package com.happyappstudio.vntax.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.happyappstudio.vntax.data.local.dao.BusinessMonthlyDao
import com.happyappstudio.vntax.data.local.dao.BusinessQuarterDao
import com.happyappstudio.vntax.data.local.dao.SalaryMonthlyDao
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity

@Database(
    entities = [
        SalaryMonthlyEntity::class,
        BusinessMonthlyEntity::class,
        BusinessQuarterEntity::class
    ],
    version = 6
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun salaryDao(): SalaryMonthlyDao
    abstract fun businessMonthlyDao(): BusinessMonthlyDao
    abstract fun businessQuarterDao(): BusinessQuarterDao


    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE salary_monthly
                    ADD COLUMN nonTaxableAllowance INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vntax_db"
                ).addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration().build()

                INSTANCE = instance
                instance
            }
        }
    }
}