package com.ser210.finalproject.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ser210.finalproject.data.entity.Friend
import com.ser210.finalproject.data.entity.FriendDao

@Database(entities = [Friend::class], version = 1)
abstract class Database : RoomDatabase() {
    abstract fun friendDao(): FriendDao
}
