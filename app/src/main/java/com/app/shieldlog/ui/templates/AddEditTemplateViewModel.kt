package com.app.shieldlog.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomField
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.domain.model.FieldType
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AddEditTemplateState(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val fields: List<CustomField> = emptyList(),
    val isSaved: Boolean = false,
    val isLoading: Boolean = false
)

class AddEditTemplateViewModel(
    private val repository: DeviceRepository,
    private val templateId: String?
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditTemplateState())
    val state: StateFlow<AddEditTemplateState> = _state.asStateFlow()

    init {
        if (templateId != null && templateId != "new") {
            loadTemplate(templateId)
        }
    }

    private fun loadTemplate(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val template = repository.getTemplateById(id)
            if (template != null) {
                _state.update { 
                    it.copy(
                        id = template.id,
                        name = template.name,
                        fields = template.fields,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }) }
    }

    fun addField() {
        val newField = CustomField(
            id = UUID.randomUUID().toString(),
            label = "",
            type = FieldType.TEXT
        )
        _state.update { it.copy(fields = it.fields + newField) }
    }

    fun onFieldLabelChange(fieldId: String, label: String) {
        val capitalizedLabel = if (label.isNotEmpty()) label.replaceFirstChar { it.uppercase() } else label
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) it.copy(label = capitalizedLabel) else it
                }
            )
        }
    }

    fun onFieldTypeChange(fieldId: String, type: FieldType) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) it.copy(type = type) else it 
                }
            )
        }
    }

    fun onFieldLockedChange(fieldId: String, isLocked: Boolean) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) it.copy(isLockedAfterSave = isLocked) else it 
                }
            )
        }
    }

    fun onFieldRequiredChange(fieldId: String, isRequired: Boolean) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) it.copy(isRequired = isRequired) else it 
                }
            )
        }
    }

    fun onFieldDescriptorChange(fieldId: String, isDescriptor: Boolean) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) {
                        it.copy(isDescriptor = isDescriptor)
                    } else {
                        // Solo uno puede ser descriptor
                        if (isDescriptor) it.copy(isDescriptor = false) else it
                    }
                }
            )
        }
    }

    fun onFieldSearchableChange(fieldId: String, isSearchable: Boolean) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { 
                    if (it.id == fieldId) it.copy(isSearchable = isSearchable) else it
                }
            )
        }
    }

    fun addFieldOption(fieldId: String, option: String) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { field ->
                    if (field.id == fieldId) {
                        field.copy(options = field.options + option)
                    } else field
                }
            )
        }
    }

    fun removeFieldOption(fieldId: String, option: String) {
        _state.update { state ->
            state.copy(
                fields = state.fields.map { field ->
                    if (field.id == fieldId) {
                        field.copy(options = field.options.filter { it != option })
                    } else field
                }
            )
        }
    }

    fun removeField(fieldId: String) {
        _state.update { it.copy(fields = it.fields.filter { it.id != fieldId }) }
    }

    fun moveFieldUp(index: Int) {
        if (index <= 0) return
        _state.update { state ->
            val fields = state.fields.toMutableList()
            val item = fields.removeAt(index)
            fields.add(index - 1, item)
            state.copy(fields = fields)
        }
    }

    fun moveFieldDown(index: Int) {
        if (index >= _state.value.fields.size - 1) return
        _state.update { state ->
            val fields = state.fields.toMutableList()
            val item = fields.removeAt(index)
            fields.add(index + 1, item)
            state.copy(fields = fields)
        }
    }

    fun saveTemplate() {
        viewModelScope.launch {
            val template = DeviceTemplate(
                id = _state.value.id,
                name = _state.value.name,
                businessId = "default_business",
                fields = _state.value.fields
            )
            repository.insertTemplate(template)
            _state.update { it.copy(isSaved = true) }
        }
    }
}
