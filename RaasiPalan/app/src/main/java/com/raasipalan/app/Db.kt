package com.raasipalan.app

import android.content.Context
import androidx.room.*

/** One row = one raasi for one day (id = dayIndex*12 + raasi) or one month (id = 1_000_000 + monthIndex*12 + raasi).
 *  g/c/f/l/h = phrase ids for General/Career/Finance/Love/Health, n = lucky number, col = colour index, s = stars (1-5). */
@Entity(tableName = "pred")
data class Pred(@PrimaryKey val id: Int, val g: Int, val c: Int, val f: Int, val l: Int, val h: Int, val n: Int, val col: Int, val s: Int)

@Dao
interface PredDao {
    @Query("SELECT * FROM pred WHERE id BETWEEN :a AND :b ORDER BY id")
    suspend fun range(a: Int, b: Int): List<Pred>
    @Query("SELECT COUNT(*) FROM pred")
    suspend fun count(): Int
    @Query("DELETE FROM pred")
    suspend fun clear()
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Pred>)
}

@Database(entities = [Pred::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): PredDao
    companion object {
        @Volatile private var inst: AppDb? = null
        fun get(c: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "raasi.db").build().also { inst = it }
        }
    }
}
