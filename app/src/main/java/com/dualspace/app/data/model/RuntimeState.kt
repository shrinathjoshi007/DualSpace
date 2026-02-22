package com.dualspace.app.data.model

/**
 * Runtime state of an app instance.
 * RUNNING: instance is currently active (app launched via Dual Space).
 * STOPPED: instance is not running.
 * CORRUPTED: instance may be invalid (e.g. after target app was updated).
 */
enum class RuntimeState {
    RUNNING,
    STOPPED,
    CORRUPTED
}
