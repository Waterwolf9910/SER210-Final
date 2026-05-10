package com.ser210.finalproject.data.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BankApi {

    @POST("api/login")
    suspend fun login(@Body body: LoginRequest): UserDto

    @POST("api/signup")
    suspend fun signup(@Body body: SignupRequest): UserDto

    @GET("api/users/{email}")
    suspend fun account(@Path("email") email: String): UserDto

    @GET("api/users/{userId}/accounts")
    suspend fun listAccounts(@Path("userId") userId: Int): List<AccountDto>

    @POST("api/users/{userId}/accounts")
    suspend fun createAccount(
        @Path("userId") userId: Int,
        @Body body: CreateAccountRequest,
    ): AccountDto

    @GET("api/accounts/{id}")
    suspend fun getAccount(@Path("id") id: Int): AccountDto

    @GET("api/accounts/by-num/{accNum}")
    suspend fun getAccountByNum(@Path("accNum") accNum: String): AccountDto

    @GET("api/accounts/{accountId}/transactions")
    suspend fun listTransactions(@Path("accountId") accountId: Int): List<TransactionDto>

    @GET("api/transactions/csv?")
    suspend fun getAccountCSV(@Query("current_year") current_year: String, @Query("current_month") current_month: String, @Query("user_id") user_id: String? = null, @Query("account_id") account_id: String? = null): String

    @GET("api/transactions/summary")
    suspend fun getTransactionSummary(@Query("current_year") current_year: String, @Query("current_month") current_month: String, @Query("user_id") user_id: String? = null, @Query("account_id") account_id: String? = null): TransactionSummaryDto

    @POST("api/transfer")
    suspend fun transfer(@Body body: TransferRequest): SuccessResponse

    @GET("api/users/{userId}/budgets")
    suspend fun listBudgets(@Path("userId") userId: Int): List<BudgetDto>

    @POST("api/users/{userId}/budgets")
    suspend fun createBudget(
        @Path("userId") userId: Int,
        @Body body: CreateBudgetRequest,
    ): BudgetDto

    @PUT("api/budgets/{id}")
    suspend fun updateBudget(
        @Path("id") id: Int,
        @Body body: UpdateBudgetRequest,
    ): BudgetDto

    @DELETE("api/budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: Int): SuccessResponse
}
