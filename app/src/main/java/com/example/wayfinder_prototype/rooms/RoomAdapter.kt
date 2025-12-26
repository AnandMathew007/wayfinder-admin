package com.example.wayfinder_prototype.rooms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wayfinder_prototype.R
import com.example.wayfinder_prototype.models.RoomModel

class RoomAdapter(
    private var items: List<RoomModel>,
    private val onClick: (RoomModel) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomVH>() {

    private var filtered: List<RoomModel> = items

    fun setAll(list: List<RoomModel>) {
        items = list
        filtered = list
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val q = query.trim().lowercase()
        filtered = if (q.isEmpty()) {
            items
        } else {
            items.filter {
                it.roomId.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomVH(v)
    }

    override fun onBindViewHolder(holder: RoomVH, position: Int) {
        val r = filtered[position]
        holder.tvRoomId.text = r.roomId
        holder.tvRoomName.text = r.name
        holder.tvFloor.text = "F${r.floor}"
        holder.itemView.setOnClickListener { onClick(r) }
    }

    override fun getItemCount(): Int = filtered.size

    class RoomVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvRoomId: TextView = view.findViewById(R.id.tvRoomId)
        val tvRoomName: TextView = view.findViewById(R.id.tvRoomName)
        val tvFloor: TextView = view.findViewById(R.id.tvFloor)
    }
}
