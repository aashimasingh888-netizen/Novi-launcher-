package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NovaDao {
    // Theme DNA Profiles
    @Query("SELECT * FROM theme_dna_profiles")
    fun observeAllProfiles(): Flow<List<ThemeDnaEntity>>

    @Query("SELECT * FROM theme_dna_profiles")
    suspend fun getAllProfilesOnce(): List<ThemeDnaEntity>

    @Query("SELECT * FROM theme_dna_profiles WHERE experienceId = :experienceId LIMIT 1")
    suspend fun getProfileOnce(experienceId: String): ThemeDnaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ThemeDnaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfiles(profiles: List<ThemeDnaEntity>)

    // Home Placements & Dock
    @Query("SELECT * FROM home_placements WHERE experienceId = :experienceId ORDER BY isInDock ASC, pageIndex ASC, orderIndex ASC")
    fun observePlacementsForExperience(experienceId: String): Flow<List<HomePlacementEntity>>

    @Query("SELECT * FROM home_placements")
    fun observeAllPlacements(): Flow<List<HomePlacementEntity>>

    @Query("SELECT * FROM home_placements")
    suspend fun getAllPlacementsOnce(): List<HomePlacementEntity>

    @Query("SELECT COUNT(*) FROM home_placements WHERE experienceId = :experienceId")
    suspend fun countPlacementsForExperience(experienceId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlacement(item: HomePlacementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlacements(items: List<HomePlacementEntity>)

    @Query("DELETE FROM home_placements WHERE id = :id")
    suspend fun deletePlacement(id: String)

    @Query("DELETE FROM home_placements WHERE packageName = :packageName")
    suspend fun deletePlacementsByPackage(packageName: String)

    @Query("DELETE FROM home_placements WHERE experienceId = :experienceId")
    suspend fun deletePlacementsForExperience(experienceId: String)

    // Folders
    @Query("SELECT * FROM folders")
    fun observeAllFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders")
    suspend fun getAllFoldersOnce(): List<FolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: FolderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolders(folders: List<FolderEntity>)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteFolder(id: String)

    // Custom Icons
    @Query("SELECT * FROM custom_icons")
    fun observeCustomIcons(): Flow<List<CustomIconEntity>>

    @Query("SELECT * FROM custom_icons")
    suspend fun getAllCustomIconsOnce(): List<CustomIconEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomIcon(icon: CustomIconEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomIcons(icons: List<CustomIconEntity>)

    @Query("DELETE FROM custom_icons WHERE packageName = :packageName")
    suspend fun deleteCustomIcon(packageName: String)

    @Query("DELETE FROM custom_icons")
    suspend fun clearAllCustomIcons()

    // Custom Widgets
    @Query("SELECT * FROM custom_widgets ORDER BY title ASC")
    fun observeCustomWidgets(): Flow<List<CustomWidgetEntity>>

    @Query("SELECT * FROM custom_widgets")
    suspend fun getAllCustomWidgetsOnce(): List<CustomWidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWidget(widget: CustomWidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWidgets(widgets: List<CustomWidgetEntity>)

    @Query("DELETE FROM custom_widgets WHERE id = :id")
    suspend fun deleteCustomWidget(id: String)

    // App Usage & Hidden Apps
    @Query("SELECT * FROM app_usage")
    fun observeAppUsage(): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE packageName = :packageName LIMIT 1")
    suspend fun getAppUsageOnce(packageName: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppUsage(usage: AppUsageEntity)
}
