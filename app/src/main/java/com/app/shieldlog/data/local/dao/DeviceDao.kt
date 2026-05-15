package com.app.shieldlog.data.local.dao

import androidx.room.*
import com.app.shieldlog.data.local.entity.DeviceEntity
import com.app.shieldlog.data.local.entity.FieldValueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices WHERE businessId = :businessId")
    fun getDevicesByBusiness(businessId: String): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getDeviceById(id: String): DeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFieldValues(values: List<FieldValueEntity>)

    @Query("SELECT * FROM field_values WHERE deviceId = :deviceId")
    suspend fun getFieldValuesForDevice(deviceId: String): List<FieldValueEntity>

    @Transaction
    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getDeviceWithValues(id: String): DeviceWithValues?

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)
}

data class DeviceWithValues(
    @Embedded val device: DeviceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "deviceId"
    )
    val values: List<FieldValueEntity>
)
