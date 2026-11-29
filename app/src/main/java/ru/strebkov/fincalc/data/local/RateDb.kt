package ru.strebkov.fincalc.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "rates")
data class RateEntity(
    @PrimaryKey val code: String,
    val name: String,
    val nominal: Int,
    val value: Double,
    val previous: Double,
    val updatedAt: Long,
)

@Dao
interface RateDao {
    @Query("SELECT * FROM rates ORDER BY code")
    fun observeAll(): Flow<List<RateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RateEntity>)

    @Query("DELETE FROM rates")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<RateEntity>) {
        clear()
        insertAll(items)
    }
}

@Database(entities = [RateEntity::class], version = 1, exportSchema = false)
abstract class RateDatabase : RoomDatabase() {
    abstract fun rateDao(): RateDao
}
