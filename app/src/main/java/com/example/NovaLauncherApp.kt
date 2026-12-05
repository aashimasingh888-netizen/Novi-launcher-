package com.example

import android.app.Application
import com.example.core.backup.ThemeBackupManager
import com.example.core.launcher.PackageRepository
import com.example.core.widget.NativeWidgetHostManager
import com.example.data.local.NovaDatabase
import com.example.data.local.NovaPreferences
import com.example.data.repository.NovaRepository

class NovaLauncherApp : Application() {

    lateinit var database: NovaDatabase
        private set
    lateinit var preferences: NovaPreferences
        private set
    lateinit var packageRepository: PackageRepository
        private set
    lateinit var widgetHostManager: NativeWidgetHostManager
        private set
    lateinit var backupManager: ThemeBackupManager
        private set
    lateinit var repository: NovaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NovaDatabase.getInstance(this)
        preferences = NovaPreferences(this)
        packageRepository = PackageRepository(this)
        widgetHostManager = NativeWidgetHostManager(this)
        backupManager = ThemeBackupManager()
        repository = NovaRepository(
            dao = database.novaDao(),
            preferences = preferences,
            packageRepository = packageRepository,
            backupManager = backupManager
        )
        packageRepository.registerPackageReceiver()
    }
}
