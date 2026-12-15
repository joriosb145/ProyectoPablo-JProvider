package cr.ac.utn.jprovider.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cr.ac.utn.jprovider.JProviderApp
import cr.ac.utn.jprovider.domain.model.User
import cr.ac.utn.jprovider.domain.repository.IUserRepository

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IUserRepository = (application as JProviderApp).userRepository

    suspend fun login(username: String, password: String): User? {
        return repository.login(username, password)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
                return UserViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
