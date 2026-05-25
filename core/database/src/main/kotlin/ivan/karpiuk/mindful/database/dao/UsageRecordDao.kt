package ivan.karpiuk.mindful.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ivan.karpiuk.mindful.database.entity.UsageRecordEntity
import kotlinx.coroutines.flow.Flow

// Abstract class (not interface) so @Transaction accumulate can have a default body.
// The UPSERT syntax (ON CONFLICT DO UPDATE) requires SQLite 3.24+ (Android 10 / API 29).
// Using IGNORE + UPDATE instead keeps us compatible with minSdk 26 (SQLite 3.18).
@Dao
abstract class UsageRecordDao {
    @Query("SELECT * FROM usage_records WHERE packageName = :packageName AND dayKey = :dayKey")
    abstract suspend fun get(
        packageName: String,
        dayKey: String,
    ): UsageRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(entity: UsageRecordEntity)

    @Query(
        """
        SELECT COALESCE(SUM(durationMs), 0)
        FROM usage_records
        WHERE dayKey = :dayKey
    """,
    )
    abstract suspend fun getTotalDurationMsForDay(dayKey: String): Long

    @Query("SELECT * FROM usage_records WHERE packageName = :packageName AND dayKey = :dayKey")
    abstract fun observe(
        packageName: String,
        dayKey: String,
    ): Flow<UsageRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertIgnore(entity: UsageRecordEntity)

    @Query("UPDATE usage_records SET durationMs = durationMs + :additionalMs WHERE packageName = :packageName AND dayKey = :dayKey")
    protected abstract suspend fun addToExisting(
        packageName: String,
        dayKey: String,
        additionalMs: Long,
    )

    @Transaction
    open suspend fun accumulate(
        packageName: String,
        dayKey: String,
        additionalMs: Long,
    ) {
        insertIgnore(UsageRecordEntity(packageName, dayKey, 0L))
        addToExisting(packageName, dayKey, additionalMs)
    }

    @Query("DELETE FROM usage_records WHERE dayKey = :dayKey")
    abstract suspend fun deleteAllForDay(dayKey: String)
}
