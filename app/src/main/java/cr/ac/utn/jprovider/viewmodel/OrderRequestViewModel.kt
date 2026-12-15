package cr.ac.utn.jprovider.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cr.ac.utn.jprovider.JProviderApp
import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.domain.repository.IOrderRequestRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrderRequestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IOrderRequestRepository = (application as JProviderApp).orderRequestRepository

    val orderRequests: StateFlow<List<OrderRequest>> = repository.getOrderRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveOrderRequest(orderRequest: OrderRequest, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            repository.insertOrderRequest(orderRequest.copy(id = 0))
            onResult(true)
        }
    }

    fun changeStatus(id: Int, status: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            repository.updateStatus(id, status)
            onResult(true)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OrderRequestViewModel::class.java)) {
                return OrderRequestViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
