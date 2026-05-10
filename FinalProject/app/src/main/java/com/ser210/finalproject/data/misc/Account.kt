package com.ser210.finalproject.data.misc

import com.ser210.finalproject.data.api.AccountDto
import com.ser210.finalproject.data.api.RetrofitClient
import kotlin.random.Random

data class Account(
    val id: Int,
    val name: String,
    val bal: Double,
    val accNum: String,
    val routeNum: String,
    val cardNum: String,
) {
    suspend fun getTransactions(): List<Transaction> {
        return RetrofitClient.api.listTransactions(id).map { it.toTransaction() }
    }

    fun getSpendingUrl(month: String): String {
        return "";
    }
}


fun createRandomAccount(): Account = Account(
    Random.nextInt(),
    "Random Acc.",
    Random.nextDouble(20.0, 10_000.0),
    Random.nextBytes(10).toHexString(),
    Random.nextBytes(10).toHexString(),
    Random.nextBytes(10).toHexString(),
)

fun AccountDto.toAccount(): Account {
    return Account(this.id, accNum = this.accNum, cardNum = this.cardNum, routeNum = this.routeNum, name = this.name, bal = this.balance )
}