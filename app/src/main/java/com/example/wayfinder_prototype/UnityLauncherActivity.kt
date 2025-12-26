package com.example.wayfinder_prototype

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.unity3d.player.UnityPlayerGameActivity

class UnityLauncherActivity : UnityPlayerGameActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("UnityLauncherActivity", "Unity Activity Created")
    }
    
    // Unity calls this method when it has finished initializing
    fun onUnityReady() {
        Log.d("UnityLauncherActivity", "Unity is ready")
        
        // Notify the main part of the app that Unity is ready
        UnityReadyNotifier.instance.onUnityReadyFromUnity()
    }

    // Fixed: UnityPlayerGameActivity in newer versions might not expose onNewIntent OR the Intent parameter is non-nullable in base
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
