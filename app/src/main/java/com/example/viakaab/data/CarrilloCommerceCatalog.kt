package com.example.viakaab.data

import com.example.viakaab.model.EatsCategory
import com.example.viakaab.model.LocalCommerce
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CarrilloCommerceCatalog {

    private val _commercesFlow = MutableStateFlow<List<LocalCommerce>>(emptyList())
    val commercesFlow: StateFlow<List<LocalCommerce>> = _commercesFlow.asStateFlow()

    private val _errorFlow = MutableStateFlow<String?>(null)
    val errorFlow: StateFlow<String?> = _errorFlow.asStateFlow()

    val commerces: List<LocalCommerce>
        get() = _commercesFlow.value

    fun updateCommerces(items: List<LocalCommerce>) {
        _commercesFlow.value = items
        _errorFlow.value = null
    }

    fun setError(message: String?) {
        _errorFlow.value = message?.takeIf { it.isNotBlank() }
    }

    fun clear() {
        _commercesFlow.value = emptyList()
        _errorFlow.value = null
    }

    fun byCategory(category: EatsCategory): List<LocalCommerce> =
        if (category == EatsCategory.ALL) commerces
        else commerces.filter { it.category == category }

    fun findById(id: String): LocalCommerce? {
        if (id.isBlank()) return null
        return commerces.firstOrNull { it.id == id }
    }
}
