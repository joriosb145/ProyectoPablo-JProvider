package cr.ac.utn.jprovider.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.jprovider.domain.model.Provider

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val contactPerson: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val photoPath: String? = null
)

fun ProviderEntity.toDomain(): Provider {
    return Provider(
        id = id,
        name = name,
        contactPerson = contactPerson,
        email = email,
        phoneNumber = phoneNumber,
        address = address,
        photoPath = photoPath
    )
}

fun Provider.toEntity(): ProviderEntity {
    return ProviderEntity(
        id = id,
        name = name,
        contactPerson = contactPerson,
        email = email,
        phoneNumber = phoneNumber,
        address = address,
        photoPath = photoPath
    )
}
