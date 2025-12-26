package com.example.wayfinder_prototype

object UnityBridge {

    @JvmStatic
    fun onUnityReady() {
        UnityReadyNotifier.instance.onUnityReadyFromUnity()
    }
}
