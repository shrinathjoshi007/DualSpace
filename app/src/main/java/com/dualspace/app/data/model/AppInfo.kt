package com.dualspace.app.data.model

data class AppInfo(
    val packageName: String,
    val appName: String,
    val iconPath: String?,
    val supportLevel: SupportLevel,
    val instanceCount: Int = 0
)
