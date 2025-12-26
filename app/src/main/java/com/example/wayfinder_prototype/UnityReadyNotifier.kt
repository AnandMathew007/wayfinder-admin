package com.example.wayfinder_prototype

import java.util.concurrent.CopyOnWriteArrayList

class UnityReadyNotifier private constructor() {

    private val listeners = CopyOnWriteArrayList<() -> Unit>()
    var ready = false
        private set

    fun registerListener(callback: () -> Unit) {
        listeners.add(callback)
        if (ready) callback()
    }

    fun onUnityReadyFromUnity() {
        ready = true
        listeners.forEach { it.invoke() }
    }

    companion object {
        val instance = UnityReadyNotifier()
    }
}
