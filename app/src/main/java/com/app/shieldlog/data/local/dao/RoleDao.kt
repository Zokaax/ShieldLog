package com.app.shieldlog.data.local.dao

import androidx.room.*
import com.app.shieldlog.data.local.entity.RoleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoleDao {
    @Query("SELECT * FROM custom_roles WHERE businessId = :businessId")
    fun getRolesForBusiness(businessId: String): Flow<List<RoleEntity>>

    @Query("SELECT * FROM custom_roles WHERE id = :id")
    suspend fun getRoleById(id: String): RoleEntity?

    @Query("SELECT * FROM custom_roles WHERE businessId = :businessId AND isFounder = 1 LIMIT 1")
    suspend fun getFounderRole(businessId: String): RoleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRole(role: RoleEntity)

    @Delete
    suspend fun deleteRole(role: RoleEntity)
}
