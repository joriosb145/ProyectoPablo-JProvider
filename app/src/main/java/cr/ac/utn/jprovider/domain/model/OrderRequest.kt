package cr.ac.utn.jprovider.domain.model

import cr.ac.utn.jprovider.util.ORDER_STATUS_PENDING

data class OrderRequest(
    val id: Int = 0,
    val providerId: Int,
    val subject: String,
    val dueDate: String,
    val message: String,
    val attachmentName: String,
    val attachmentUri: String,
    val status: String = ORDER_STATUS_PENDING
)
