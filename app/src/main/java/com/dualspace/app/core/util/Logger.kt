package com.dualspace.app.core.util

import timber.log.Timber

/**
 * Logger utility wrapper for Timber
 * Provides structured logging throughout the app
 */
object Logger {
    
    fun d(message: String, vararg args: Any?) {
        Timber.d(message, *args)
    }
    
    fun d(throwable: Throwable?, message: String, vararg args: Any?) {
        Timber.d(throwable, message, *args)
    }
    
    fun i(message: String, vararg args: Any?) {
        Timber.i(message, *args)
    }
    
    fun i(throwable: Throwable?, message: String, vararg args: Any?) {
        Timber.i(throwable, message, *args)
    }
    
    fun w(message: String, vararg args: Any?) {
        Timber.w(message, *args)
    }
    
    fun w(throwable: Throwable?, message: String, vararg args: Any?) {
        Timber.w(throwable, message, *args)
    }
    
    fun e(message: String, vararg args: Any?) {
        Timber.e(message, *args)
    }
    
    fun e(throwable: Throwable?, message: String, vararg args: Any?) {
        Timber.e(throwable, message, *args)
    }
    
    fun e(throwable: Throwable?) {
        Timber.e(throwable)
    }
}
