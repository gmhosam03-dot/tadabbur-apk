package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_ayahs")
data class FavoriteAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val surahName: String,
    val ayahText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ayah_notes")
data class AyahNoteEntity(
    @PrimaryKey val globalNumber: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val surahName: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "azkar_progress", primaryKeys = ["dateKey", "zekrId"])
data class AzkarProgressEntity(
    val dateKey: String,
    val zekrId: String,
    val count: Int
)

@Entity(tableName = "daily_counters")
data class DailyCounterEntity(
    @PrimaryKey val dateKey: String,
    val salawatCount: Int = 0,
    val tasbeehCount: Int = 0
)

@Entity(tableName = "khatma_days")
data class KhatmaDayEntity(
    @PrimaryKey val dayNumber: Int, // 1..30 (each corresponds to 1 Juz)
    val completed: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "ramadan_fasts", primaryKeys = ["hijriYear", "ramadanDay"])
data class RamadanFastEntity(
    val hijriYear: Int,
    val ramadanDay: Int, // 1..30
    val fasted: Boolean = false
)

@Dao
interface FavoriteAyahDao {
    @Query("SELECT * FROM favorite_ayahs ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteAyahEntity>>

    @Query("SELECT globalNumber FROM favorite_ayahs")
    fun observeIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteAyahEntity)

    @Query("DELETE FROM favorite_ayahs WHERE globalNumber = :globalNumber")
    suspend fun deleteByGlobalNumber(globalNumber: Int)
}

@Dao
interface AyahNoteDao {
    @Query("SELECT * FROM ayah_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<AyahNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AyahNoteEntity)

    @Query("DELETE FROM ayah_notes WHERE globalNumber = :globalNumber")
    suspend fun deleteByGlobalNumber(globalNumber: Int)
}

@Dao
interface AzkarProgressDao {
    @Query("SELECT * FROM azkar_progress WHERE dateKey = :dateKey")
    fun observeForDate(dateKey: String): Flow<List<AzkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AzkarProgressEntity)

    @Query("DELETE FROM azkar_progress WHERE dateKey = :dateKey AND zekrId = :zekrId")
    suspend fun resetOne(dateKey: String, zekrId: String)

    @Query("DELETE FROM azkar_progress WHERE dateKey = :dateKey AND zekrId LIKE :prefix")
    suspend fun resetCategory(dateKey: String, prefix: String)
}

@Dao
interface DailyCounterDao {
    @Query("SELECT * FROM daily_counters WHERE dateKey = :dateKey")
    fun observeForDate(dateKey: String): Flow<DailyCounterEntity?>

    @Query("SELECT * FROM daily_counters WHERE dateKey = :dateKey")
    suspend fun getForDate(dateKey: String): DailyCounterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyCounterEntity)
}

@Dao
interface KhatmaDao {
    @Query("SELECT * FROM khatma_days ORDER BY dayNumber ASC")
    fun observeAll(): Flow<List<KhatmaDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: KhatmaDayEntity)

    @Query("DELETE FROM khatma_days")
    suspend fun resetAll()
}

@Dao
interface RamadanFastDao {
    @Query("SELECT * FROM ramadan_fasts WHERE hijriYear = :hijriYear ORDER BY ramadanDay ASC")
    fun observeForYear(hijriYear: Int): Flow<List<RamadanFastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RamadanFastEntity)
}

@Database(
    entities = [
        FavoriteAyahEntity::class,
        AyahNoteEntity::class,
        AzkarProgressEntity::class,
        DailyCounterEntity::class,
        KhatmaDayEntity::class,
        RamadanFastEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TadabborDatabase : RoomDatabase() {
    abstract fun favoriteAyahDao(): FavoriteAyahDao
    abstract fun ayahNoteDao(): AyahNoteDao
    abstract fun azkarProgressDao(): AzkarProgressDao
    abstract fun dailyCounterDao(): DailyCounterDao
    abstract fun khatmaDao(): KhatmaDao
    abstract fun ramadanFastDao(): RamadanFastDao
}
