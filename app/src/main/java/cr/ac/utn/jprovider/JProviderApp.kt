package cr.ac.utn.jprovider

import android.app.Application
import cr.ac.utn.jprovider.data.local.AppDatabase
import cr.ac.utn.jprovider.data.local.OrderRequestRoomRepository
import cr.ac.utn.jprovider.data.local.ProviderRoomRepository
import cr.ac.utn.jprovider.data.local.UserRoomRepository
import cr.ac.utn.jprovider.domain.repository.IOrderRequestRepository
import cr.ac.utn.jprovider.domain.repository.IProviderRepository
import cr.ac.utn.jprovider.domain.repository.IUserRepository

class JProviderApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val providerRepository: IProviderRepository by lazy {
        ProviderRoomRepository(database.providerDao())
    }

    val orderRequestRepository: IOrderRequestRepository by lazy {
        OrderRequestRoomRepository(database.orderRequestDao())
    }

    val userRepository: IUserRepository by lazy {
        UserRoomRepository(database.userDao())
    }

}
