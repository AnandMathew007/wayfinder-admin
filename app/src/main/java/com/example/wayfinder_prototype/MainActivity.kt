package com.example.wayfinder_prototype

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wayfinder_prototype.models.RoomModel
import com.example.wayfinder_prototype.rooms.RoomAdapter
import com.example.wayfinder_prototype.rooms.RoomsLoader
import com.unity3d.player.UnityPlayer
import org.json.JSONObject
import java.util.ArrayDeque

class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivityUI"
    private val pendingMessages = ArrayDeque<String>()
    @Volatile private var unityReady = false

    private lateinit var adapter: RoomAdapter
    private var rooms: List<RoomModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // UI
        val searchView = findViewById<SearchView>(R.id.searchView)
        val rvRooms = findViewById<RecyclerView>(R.id.rvRooms)

        adapter = RoomAdapter(emptyList()) { room -> onRoomSelected(room) }
        rvRooms.layoutManager = LinearLayoutManager(this)
        rvRooms.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
        rvRooms.adapter = adapter

        rooms = RoomsLoader.loadRoomsFromAssets(this, "rooms.json")
        adapter.setAll(rooms)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText ?: "")
                return true
            }
        })

        // 🔥 Listen for Unity readiness
        UnityReadyNotifier.instance.registerListener {
            runOnUiThread {
                unityReady = true
                flushPendingMessages()
                Log.d(TAG, "Unity ready (MainActivity notified)")
            }
        }

        // 🔥🔥🔥 THIS WAS MISSING — START UNITY EXPLICITLY
        startActivity(
            Intent(this, UnityLauncherActivity::class.java)
        )
    }

    private fun onRoomSelected(room: RoomModel) {
        Log.d(TAG, "Selected room: ${room.roomId} (${room.x}, ${room.z})")

        val payload = JSONObject().apply {
            put("x", room.x)
            put("z", room.z)
            put("floor", room.floor)
            put("roomId", room.roomId)
            put("name", room.name)
        }

        sendToUnityWithQueue(payload.toString())
    }

    private fun sendToUnityWithQueue(json: String) {
        if (unityReady) {
            UnityPlayer.UnitySendMessage(
                "LocationManager",
                "OnLocationUpdate",
                json
            )
            Log.d(TAG, "Sent to Unity: $json")
        } else {
            pendingMessages.addLast(json)
            Log.d(TAG, "Queued JSON (Unity not ready): $json")
        }
    }

    private fun flushPendingMessages() {
        while (pendingMessages.isNotEmpty()) {
            val json = pendingMessages.removeFirst()
            UnityPlayer.UnitySendMessage(
                "LocationManager",
                "OnLocationUpdate",
                json
            )
            Log.d(TAG, "Flushed queued to Unity: $json")
        }
    }
}
