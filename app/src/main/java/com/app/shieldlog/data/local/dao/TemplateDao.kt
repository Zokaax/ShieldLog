package com.app.shieldlog.data.local.dao

import androidx.room.*
import com.app.shieldlog.data.local.entity.CustomFieldEntity
import com.app.shieldlog.data.local.entity.TemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM device_templates WHERE businessId = :businessId")
    fun getTemplatesByBusiness(businessId: String): Flow<List<TemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFields(fields: List<CustomFieldEntity>)

    @Transaction
    @Query("SELECT * FROM device_templates WHERE id = :templateId")
    suspend fun getTemplateWithFields(templateId: String): TemplateWithFields?

    @Transaction
    @Query("SELECT * FROM device_templates WHERE businessId = :businessId")
    fun getTemplatesWithFields(businessId: String): Flow<List<TemplateWithFields>>
}

data class TemplateWithFields(
    @Embedded val template: TemplateEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "templateId"
    )
    val fields: List<CustomFieldEntity>
)
