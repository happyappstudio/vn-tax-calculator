package com.happyappstudio.vntax.data.local.dao

import androidx.room.*
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity

@Dao
interface SalaryMonthlyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SalaryMonthlyEntity)

    @Query("SELECT * FROM salary_monthly WHERE year = :year AND month = :month")
    suspend fun getByYearMonth(year: Int, month: Int): SalaryMonthlyEntity?

    @Query("SELECT * FROM salary_monthly WHERE year = :year")
    suspend fun getByYear(year: Int): List<SalaryMonthlyEntity>

    @Query("DELETE FROM salary_monthly WHERE year = :year AND month = :month")
    suspend fun delete(year: Int, month: Int)

    @Query("SELECT DISTINCT year FROM salary_monthly")
    suspend fun getAllYears(): List<Int>
}