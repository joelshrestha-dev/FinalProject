package com.example.finalproject.data

import androidx.room3.*
import com.example.finalproject.data.model.Link
import kotlinx.coroutines.flow.Flow

@Dao
interface LinksDao {
    @Query("SELECT * FROM links") // TODO - PROPERLY FORMAT SELECT STATEMENT FROM MODEL
    suspend fun getLinks(): List<Link>

    @Query("SELECT * FROM links")
    fun getLinksAsFlow(): Flow<List<Link>>

    @Insert
    suspend fun addLink(link: Link)

    @Delete
    suspend fun deleteLink(link: Link)

    @Update
    suspend fun updateLink(link: Link)
}

@Database(entities = [Link::class, SiteIcon::class], version = 2, exportSchema = false)
// for db reset -> adb shell pm clear com.example.finalproject
abstract class LinksDatabase : RoomDatabase() {
    abstract fun linksDao(): LinksDao
    abstract fun siteIconDao(): SiteIconDao
}

@Entity(tableName = "site_icons")
data class SiteIcon(
    @PrimaryKey val site: String,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val bytes: ByteArray
)

@Dao
interface SiteIconDao {
    @Query("SELECT bytes FROM site_icons WHERE site = :site")
    suspend fun findBytes(site: String): ByteArray?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(icon: SiteIcon)
}
