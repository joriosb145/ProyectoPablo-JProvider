package cr.ac.utn.jprovider.domain.repository

import cr.ac.utn.jprovider.domain.model.OrderRequest
import kotlinx.coroutines.flow.Flow

interface IOrderRequestRepository {
    fun getOrderRequests(): Flow<List<OrderRequest>>
    suspend fun insertOrderRequest(orderRequest: OrderRequest): Long
    suspend fun updateStatus(id: Int, status: String)
}
