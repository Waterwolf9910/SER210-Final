package com.ser210.finalproject.data.misc

import com.ser210.finalproject.data.api.TransactionDto
import java.util.Date
import kotlin.random.Random

data class Transaction(var transact_id: String, val vendor_name: String, val amount: Double, val date: Date) {

}


fun createRandomTransaction(): Transaction = Transaction(
    Random.nextBytes(12).toHexString(),
    "Random Vendor Inc.",
    Random.nextDouble(-100_000.0, 100_000.0),
    Date()
)

fun TransactionDto.toTransaction(): Transaction = Transaction(this.id.toString(), this.vendorName!!, this.amount, Date(this.date * 1000))