package com.ser210.finalproject.data.misc

import java.util.Date

data object Demo {
    val Transaction = Transaction("fe820ab8edd839c19", "Gamer Studios LLC.", 10000.0, Date())

    val Account = Account(
//        "6fa5ed567291ffb",
        4,
        "Master Card",
        3000.0,
        "9382910470",
        "8156310313",
        "384920482648",
    )
}