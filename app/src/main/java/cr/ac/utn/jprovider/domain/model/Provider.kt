package cr.ac.utn.jprovider.domain.model

data class Provider(
    val id: Int = 0,
    val name: String,
    val contactPerson: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val photoPath: String? = null
)
