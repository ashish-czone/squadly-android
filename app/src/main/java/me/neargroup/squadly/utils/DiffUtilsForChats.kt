package me.neargroup.squadly.utils

import androidx.recyclerview.widget.DiffUtil
import me.neargroup.squadly.room_db.tables.ChatsModel

class DiffUtilsForChats(private var oldItems: List<ChatsModel>, private var newItems: List<ChatsModel>) :
    DiffUtil.Callback() {


    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldItems[oldItemPosition].matchId == newItems[newItemPosition].matchId

    override fun getOldListSize() = oldItems.size

    override fun getNewListSize() = newItems.size

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldItems[oldItemPosition] == newItems[newItemPosition]

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        return super.getChangePayload(oldItemPosition, newItemPosition)
    }
}