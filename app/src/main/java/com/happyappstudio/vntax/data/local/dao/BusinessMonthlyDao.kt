package com.happyappstudio.vntax.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessMonthlyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BusinessMonthlyEntity)

    @Query("SELECT * FROM business_monthly WHERE year = :year AND month = :month LIMIT 1")
    suspend fun get(year: Int, month: Int): BusinessMonthlyEntity?

    @Query("SELECT * FROM business_monthly WHERE year = :year")
    suspend fun getByYear(year: Int): List<BusinessMonthlyEntity>

    @Query("""
        SELECT * FROM business_monthly
        WHERE year = :year AND month = :month
        LIMIT 1
        """)
    fun getFlow(
        year: Int,
        month: Int
    ): Flow<BusinessMonthlyEntity?>

    @Query("""
        SELECT * FROM business_monthly
        WHERE year = :year
        AND month BETWEEN :start AND :end
        """)
    suspend fun getQuarter(
        year: Int,
        start: Int,
        end: Int
    ): List<BusinessMonthlyEntity>

    @Query("""
        DELETE FROM business_monthly
        WHERE year = :year AND month = :month
        """)
    suspend fun delete(
        year: Int,
        month: Int
    )
}