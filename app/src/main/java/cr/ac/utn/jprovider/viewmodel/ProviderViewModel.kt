package cr.ac.utn.jprovider.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cr.ac.utn.jprovider.JProviderApp
import cr.ac.utn.jprovider.domain.model.Provider
import cr.ac.utn.jprovider.domain.repository.IProviderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProviderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IProviderRepository = (application as JProviderApp).providerRepository

    val providers: StateFlow<List<Provider>> = repository.getProviders()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    suspend fun getProviderById(id: Int): Provider? {
        return repository.getProviderById(id)
    }

    suspend fun getNextProviderId(): Int {
        return repository.getNextProviderId()
    }

    fun saveProvider(provider: Provider, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val providerToInsert = provider.copy(id = 0)
            repository.insertProvider(providerToInsert)
            onResult(true)
        }
    }

    fun updateProvider(provider: Provider, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getProviderById(provider.id)
            if (existing == null) {
                onResult(false)
                return@launch
            }

            repository.updateProvider(provider)
            onResult(true)
        }
    }

    fun removeProvider(id: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            repository.deleteProvider(id)
            onResult(true)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProviderViewModel::class.java)) {
                return ProviderViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
