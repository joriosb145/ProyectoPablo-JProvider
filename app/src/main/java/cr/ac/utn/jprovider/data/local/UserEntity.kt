package cr.ac.utn.jprovider.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.jprovider.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val username: String,
    val password: String
)

fun UserEntity.toDomain(): User {
    return User(
        username = username,
        password = password
    )
}
