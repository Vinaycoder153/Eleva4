package com.studentgrowthos.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Root Application class. Hilt entry point for the whole DI graph.
 */
@HiltAndroidApp
class StudentGrowthOSApp : Application()
