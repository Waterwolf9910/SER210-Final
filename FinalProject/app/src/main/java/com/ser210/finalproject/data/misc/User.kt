package com.ser210.finalproject.data.misc

import com.ser210.finalproject.data.api.UserDto
import com.ser210.finalproject.data.entity.Friend
import kotlin.random.Random

//TODO: Implement Rest
data class User(val name: String, val id: Int, val number: String) {
    fun getFriends(): Array<Friend> {
        return arrayOf()
    }
}

//fun createRandomUser() = User("User", Random.nextBytes(16).toHexString(), "2033759274")
fun createRandomUser() = User("User", Random.nextInt(), "2033759274")

fun UserDto.toUser(): User {
    return User(this.name, this.id, this.number!!)
}
