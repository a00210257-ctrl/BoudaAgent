package com.bouda.skydive

import android.app.Service
import android.content.Intent
import android.os.IBinder

class OverlayKillSwitchService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
