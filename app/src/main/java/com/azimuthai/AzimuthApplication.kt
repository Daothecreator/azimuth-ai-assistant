package com.azimuthai

import android.app.Application
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.multidex.MultiDex
import androidx.work.Configuration
import com.azimuthai.security.SecurityManager
import com.azimuthai.utils.Logger
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

/**
 * Main application class for Azimuth AI Assistant
 * Initializes core components, dependency injection, and global configurations
 */
@HiltAndroidApp
class AzimuthApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var securityManager: SecurityManager

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        MultiDex.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        
        // Initialize security first
        securityManager.initialize()
        
        // Initialize logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(ReleaseTree())
        }
        
        // Initialize app components
        initializeApp()
        
        Logger.d("AzimuthApplication", "Application initialized successfully")
    }

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) android.util.Log.DEBUG else android.util.Log.ERROR)
            .build()
    }

    private fun initializeApp() {
        try {
            // Initialize core managers
            appContext = applicationContext
            
            // Initialize performance monitoring
            initializePerformanceMonitoring()
            
            // Initialize memory management
            initializeMemoryManagement()
            
            Logger.d("AzimuthApplication", "All components initialized")
            
        } catch (e: Exception) {
            Logger.e("AzimuthApplication", "Failed to initialize application", e)
        }
    }

    private fun initializePerformanceMonitoring() {
        // Initialize performance monitoring for production
        if (!BuildConfig.DEBUG) {
            // Add performance monitoring for release builds
        }
    }

    private fun initializeMemoryManagement() {
        // Configure memory management for AI workloads
        Runtime.getRuntime().addShutdownHook(Thread {
            Logger.d("AzimuthApplication", "Application shutting down")
        })
    }

    companion object {
        lateinit var appContext: Context
            private set
    }
}

/**
 * Custom Timber tree for release builds
 */
class ReleaseTree : Timber.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Log to secure storage or remote service for production
        // This prevents sensitive information from being logged
        if (priority >= android.util.Log.WARN) {
            // Log warnings and errors to secure storage
        }
    }
}