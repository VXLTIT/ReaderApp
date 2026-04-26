package com.example.readerapp.ui.opds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.OpdsCatalog
import com.example.readerapp.data.repository.OpdsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class OpdsCatalogViewModel @Inject constructor(
    private val opdsRepository: OpdsRepository
) : ViewModel() {
    val opdsList = opdsRepository.observeOpdsCatalogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addCatalog(title: String, url: String) {
        viewModelScope.launch {
            opdsRepository.insertOpdsCatalog(OpdsCatalog(title = title, url = url, description = ""))
        }
    }

    fun deleteCatalog(opds: OpdsCatalog) {
        viewModelScope.launch {
            opdsRepository.deleteOpdsCatalog(opds)
        }
    }

    fun updateCatalog(catalog: OpdsCatalog) {
        viewModelScope.launch {
            opdsRepository.updateOpdsCatalog(catalog)
        }
    }
}