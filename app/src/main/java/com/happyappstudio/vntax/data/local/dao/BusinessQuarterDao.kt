package com.happyappstudio.vntax.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity

@Dao
interface BusinessQuarterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BusinessQuarterEntity)

    @Query("""
    SELECT * FROM business_quarter
    WHERE year = :year
    """)
    suspend fun getByYear(year: Int): List<BusinessQuarterEntity>

    @Query("""
    SELECT * FROM business_quarter
    WHERE year = :year AND quarter = :quarter
    """)
    suspend fun get(year: Int, quarter: Int): BusinessQuarterEntity?

    @Query("""
    DELETE FROM business_quarter
    WHERE year = :year AND quarter = :quarter
    """)
    suspend fun delete(
        year: Int,
        quarter: Int
    )
}