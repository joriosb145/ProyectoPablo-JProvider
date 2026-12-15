package cr.ac.utn.jprovider.data.local

import cr.ac.utn.jprovider.domain.model.User
import cr.ac.utn.jprovider.domain.repository.IUserRepository

class UserRoomRepository(private val userDao: UserDao) : IUserRepository {

    override suspend fun login(username: String, password: String): User? {
        return userDao.login(username, password)?.toDomain()
    }
}
