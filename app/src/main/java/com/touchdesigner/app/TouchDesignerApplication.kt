package com.touchdesigner.app

import android.app.Application

/**
 * Application class for TouchDesigner.
 * 
 * Can be used for:
 * - Dependency injection setup
 * - Analytics initialization
 * - Crash reporting
 * - App-wide configuration
 */
class TouchDesignerApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize any app-wide services here
        // e.g., Timber, Firebase, Dependency Injection
    }
}
