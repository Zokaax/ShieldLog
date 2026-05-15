package com.app.shieldlog.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplateManagementState(
    val templates: List<DeviceTemplate> = emptyList(),
    val isLoading: Boolean = false
)

class TemplateManagementViewModel(
    private val repository: DeviceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TemplateManagementState())
    val state: StateFlow<TemplateManagementState> = _state.asStateFlow()

    init {
        loadTemplates()
    }

    private fun loadTemplates() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.getTemplates("default_business").collect { templates ->
                _state.update { it.copy(templates = templates, isLoading = false) }
            }
        }
    }

    fun deleteTemplate(id: String) {
        // TODO: Implement delete in repository if needed
    }

    fun moveTemplateUp(index: Int) {
        if (index <= 0) return
        viewModelScope.launch {
            val templates = _state.value.templates.toMutableList()
            val item = templates.removeAt(index)
            templates.add(index - 1, item)
            
            // Actualizar orden en la base de datos
            templates.forEachIndexed { i, template ->
                repository.insertTemplate(template.copy(order = i))
            }
        }
    }

    fun moveTemplateDown(index: Int) {
        if (index >= _state.value.templates.size - 1) return
        viewModelScope.launch {
            val templates = _state.value.templates.toMutableList()
            val item = templates.removeAt(index)
            templates.add(index + 1, item)
            
            // Actualizar orden en la base de datos
            templates.forEachIndexed { i, template ->
                repository.insertTemplate(template.copy(order = i))
            }
        }
    }
}
