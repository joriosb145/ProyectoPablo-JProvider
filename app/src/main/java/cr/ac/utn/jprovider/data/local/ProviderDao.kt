package cr.ac.utn.jprovider.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProviderDao {
    @Query("SELECT * FROM providers")
    fun getAllProviders(): Flow<List<ProviderEntity>>

    @Query("SELECT IFNULL(MAX(id), 0) + 1 FROM providers")
    suspend fun getNextProviderId(): Int

    @Query("SELECT * FROM providers WHERE id = :idProvider")
    suspend fun getProviderById(idProvider: Int): ProviderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvider(provider: ProviderEntity): Long

    @Update
    suspend fun updateProvider(provider: ProviderEntity)

    @Query("DELETE FROM providers WHERE id = :idProvider")
    suspend fun deleteProviderById(idProvider: Int)
}
