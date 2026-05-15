package com.app.shieldlog.data.local.dao

import androidx.room.*
import com.app.shieldlog.data.local.entity.StatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusDao {
    @Query("SELECT * FROM device_statuses WHERE businessId = :businessId ORDER BY `order` ASC")
    fun getStatusesForBusiness(businessId: String): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Update
    suspend fun updateStatus(status: StatusEntity)

    @Delete
    suspend fun deleteStatus(status: StatusEntity)

    @Query("SELECT COUNT(*) FROM device_statuses WHERE businessId = :businessId")
    suspend fun getStatusCount(businessId: String): Int
}
