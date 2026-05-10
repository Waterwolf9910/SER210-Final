package com.ser210.finalproject.data.api

import com.google.gson.annotations.SerializedName


data class UserDto(
    val id: Int,
    val username: String,
    val name: String,
    val email: String,
    val number: String? = null,
    @SerializedName("friend_numbers") val friendNumbers: List<String> = emptyList(),
)

data class AccountDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val name: String,
    val balance: Double,
    @SerializedName("acc_num") val accNum: String,
    @SerializedName("route_num") val routeNum: String,
    @SerializedName("card_num") val cardNum: String,
)

data class TransactionDto(
    val id: Int,
    @SerializedName("account_id") val accountId: Int,
    @SerializedName("vendor_name") val vendorName: String?,
    val amount: Double,
    val category: String?,
    val date: Long,
)

data class BudgetDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val category: String,
    @SerializedName("monthly_limit") val monthlyLimit: Double,
)

data class TransactionSummaryDto(val earned: Double, val spent: Double)

data class SuccessResponse(val success: Boolean)

data class ErrorResponse(val error: String)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class SignupRequest(
    val username: String,
    val password: String,
    val name: String,
    val email: String,
    val number: String? = null,
    val dob: Long? = null,
)

data class CreateAccountRequest(
    val name: String,
    @SerializedName("initial_balance") val initialBalance: Double? = null,
)

data class TransferRequest(
    @SerializedName("from_account_id") val fromAccountId: Int,
    @SerializedName("to_account_id") val toAccountId: Int? = null,
    @SerializedName("to_account_num") val toAccNum: String? = null,
    @SerializedName("to_user_num") val toUserNum: String? = null,
    val amount: Double,
)

data class CreateBudgetRequest(
    val category: String,
    @SerializedName("monthly_limit") val monthlyLimit: Double,
)

data class UpdateBudgetRequest(
    val category: String? = null,
    @SerializedName("monthly_limit") val monthlyLimit: Double? = null,
)
