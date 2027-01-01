package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "widget_items")
data class WidgetEntity(
    @PrimaryKey val id: String,
    val type: String,
    val sortOrder: Int,
    val title: String,
    val subtitle: String,
    val meta: String,
    val photoIndex: Int,
    val size: String = WidgetSize.SMALL.name
)

@Entity(tableName = "home_app_layout")
data class HomeAppLayoutEntity(
    @PrimaryKey val appId: String,
    val homePage: Int,
    val homeOrder: Int,
    val dockOrder: Int,
    val linkedPackage: String? = null
)

@Entity(tableName = "note_tasks")
data class NoteTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isDone: Boolean
)

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widget_items ORDER BY sortOrder ASC")
    fun observeWidgets(): Flow<List<WidgetEntity>>

    @Query("SELECT COUNT(*) FROM widget_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WidgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WidgetEntity)

    @Query("DELETE FROM widget_items WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface HomeAppLayoutDao {
    @Query("SELECT * FROM home_app_layout")
    fun observeLayouts(): Flow<List<HomeAppLayoutEntity>>

    @Query("SELECT COUNT(*) FROM home_app_layout")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HomeAppLayoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HomeAppLayoutEntity)
}

@Dao
interface NoteTaskDao {
    @Query("SELECT * FROM note_tasks ORDER BY id ASC")
    fun observeTasks(): Flow<List<NoteTaskEntity>>

    @Query("SELECT COUNT(*) FROM note_tasks")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tasks: List<NoteTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: NoteTaskEntity)

    @Query("DELETE FROM note_tasks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [WidgetEntity::class, HomeAppLayoutEntity::class, NoteTaskEntity::class],
    version = 3,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun widgetDao(): WidgetDao
    abstract fun homeAppLayoutDao(): HomeAppLayoutDao
    abstract fun noteTaskDao(): NoteTaskDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "padhome_launcher.db"
                ).fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
