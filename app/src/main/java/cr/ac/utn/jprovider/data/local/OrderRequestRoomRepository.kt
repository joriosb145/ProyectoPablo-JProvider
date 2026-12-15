package cr.ac.utn.jprovider.data.local

import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.domain.repository.IOrderRequestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRequestRoomRepository(private val orderRequestDao: OrderRequestDao) : IOrderRequestRepository {

    override fun getOrderRequests(): Flow<List<OrderRequest>> {
        return orderRequestDao.getAllOrderRequests().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertOrderRequest(orderRequest: OrderRequest): Long {
        return orderRequestDao.insertOrderRequest(orderRequest.toEntity())
    }

    override suspend fun updateStatus(id: Int, status: String) {
        orderRequestDao.updateStatus(id, status)
    }
}
