package com.happyappstudio.vntax.core.device

import android.content.Context
import android.provider.Settings
import java.util.*

object DeviceManager {

    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: UUID.randomUUID().toString()
    }
}