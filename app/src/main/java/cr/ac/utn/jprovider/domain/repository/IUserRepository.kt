package cr.ac.utn.jprovider.domain.repository

import cr.ac.utn.jprovider.domain.model.User

interface IUserRepository {
    suspend fun login(username: String, password: String): User?
}
