package com.example.wayfinder_prototype.rooms

import android.content.Context
import android.util.Log
import com.example.wayfinder_prototype.models.RoomModel
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader

object RoomsLoader {
    private const val TAG = "RoomsLoader"

    // fileName relative to assets root
    fun loadRoomsFromAssets(context: Context, fileName: String = "rooms.json"): List<RoomModel> {
        try {
            val input = context.assets.open(fileName)
            val br = BufferedReader(input.reader())
            val sb = StringBuilder()
            br.forEachLine { sb.append(it) }
            val jsonStr = sb.toString().trim()
            br.close()

            // The file may be an object with "rooms":[...], or might be an array. Normalize.
            val roomsArray: JSONArray = if (jsonStr.trimStart().startsWith("{")) {
                val top = JSONObject(jsonStr)
                if (top.has("rooms")) top.getJSONArray("rooms") else JSONArray()
            } else {
                JSONArray(jsonStr)
            }

            val out = mutableListOf<RoomModel>()
            for (i in 0 until roomsArray.length()) {
                val o = roomsArray.getJSONObject(i)
                val roomId = o.optString("roomId", o.optString("id", ""))
                val name = o.optString("name", roomId)
                val floor = o.optInt("floor", 1)
                val x = o.optDouble("x", 0.0)
                val y = o.optDouble("y", 0.0)
                val z = o.optDouble("z", 0.0)
                out.add(RoomModel(roomId, name, floor, x, y, z))
            }
            Log.d(TAG, "Loaded ${out.size} rooms from assets/$fileName")
            return out
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to load rooms.json from assets: ${ex.message}")
            return emptyList()
        }
    }
}
