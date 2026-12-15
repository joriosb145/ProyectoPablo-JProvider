package cr.ac.utn.jprovider.domain.repository

import cr.ac.utn.jprovider.domain.model.Provider
import kotlinx.coroutines.flow.Flow

interface IProviderRepository {
    fun getProviders(): Flow<List<Provider>>
    suspend fun getProviderById(id: Int): Provider?
    suspend fun getNextProviderId(): Int
    suspend fun insertProvider(provider: Provider): Long
    suspend fun updateProvider(provider: Provider)
    suspend fun deleteProvider(id: Int)
}
