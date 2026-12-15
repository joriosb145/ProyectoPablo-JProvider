package cr.ac.utn.jprovider.data.local

import cr.ac.utn.jprovider.domain.model.Provider
import cr.ac.utn.jprovider.domain.repository.IProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProviderRoomRepository(private val providerDao: ProviderDao) : IProviderRepository {

    override fun getProviders(): Flow<List<Provider>> {
        return providerDao.getAllProviders().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getProviderById(id: Int): Provider? {
        return providerDao.getProviderById(id)?.toDomain()
    }

    override suspend fun getNextProviderId(): Int {
        return providerDao.getNextProviderId()
    }

    override suspend fun insertProvider(provider: Provider): Long {
        return providerDao.insertProvider(provider.toEntity())
    }

    override suspend fun updateProvider(provider: Provider) {
        providerDao.updateProvider(provider.toEntity())
    }

    override suspend fun deleteProvider(id: Int) {
        providerDao.deleteProviderById(id)
    }
}
