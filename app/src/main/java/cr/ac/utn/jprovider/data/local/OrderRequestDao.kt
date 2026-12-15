package cr.ac.utn.jprovider.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderRequestDao {
    @Query("SELECT * FROM order_requests")
    fun getAllOrderRequests(): Flow<List<OrderRequestEntity>>

    @Insert
    suspend fun insertOrderRequest(orderRequest: OrderRequestEntity): Long

    @Query("UPDATE order_requests SET status = :status WHERE id = :idOrderRequest")
    suspend fun updateStatus(idOrderRequest: Int, status: String)
}
