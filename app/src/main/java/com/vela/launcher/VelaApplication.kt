package com.vela.launcher

import android.app.Application
import com.vela.launcher.data.ContactsRepository
import com.vela.launcher.data.IconPackRepository
import com.vela.launcher.data.InstalledAppsRepository
import com.vela.launcher.data.LauncherPreferencesRepository
import com.vela.launcher.data.NewsRepository
import com.vela.launcher.data.WallpaperRepository
import com.vela.launcher.data.WidgetsRepository

class VelaApplication : Application() {

    lateinit var preferencesRepository: LauncherPreferencesRepository
        private set
    lateinit var iconPackRepository: IconPackRepository
        private set
    lateinit var installedAppsRepository: InstalledAppsRepository
        private set
    lateinit var contactsRepository: ContactsRepository
        private set
    lateinit var wallpaperRepository: WallpaperRepository
        private set
    lateinit var widgetsRepository: WidgetsRepository
        private set
    lateinit var newsRepository: NewsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = LauncherPreferencesRepository(this)
        iconPackRepository = IconPackRepository(this)
        installedAppsRepository = InstalledAppsRepository(this, iconPackRepository)
        contactsRepository = ContactsRepository(this)
        wallpaperRepository = WallpaperRepository(this)
        widgetsRepository = WidgetsRepository(this)
        newsRepository = NewsRepository(this)
    }
}
