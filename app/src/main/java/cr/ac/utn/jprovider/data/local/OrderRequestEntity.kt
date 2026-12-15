package cr.ac.utn.jprovider.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.jprovider.domain.model.OrderRequest
import cr.ac.utn.jprovider.util.ORDER_STATUS_PENDING

@Entity(tableName = "order_requests")
data class OrderRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val providerId: Int,
    val subject: String,
    val dueDate: String,
    val message: String,
    val attachmentName: String,
    val attachmentUri: String,
    val status: String = ORDER_STATUS_PENDING
)

fun OrderRequestEntity.toDomain(): OrderRequest {
    return OrderRequest(
        id = id,
        providerId = providerId,
        subject = subject,
        dueDate = dueDate,
        message = message,
        attachmentName = attachmentName,
        attachmentUri = attachmentUri,
        status = status
    )
}

fun OrderRequest.toEntity(): OrderRequestEntity {
    return OrderRequestEntity(
        id = id,
        providerId = providerId,
        subject = subject,
        dueDate = dueDate,
        message = message,
        attachmentName = attachmentName,
        attachmentUri = attachmentUri,
        status = status
    )
}
