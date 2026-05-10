package com.ser210.finalproject.data.misc

import androidx.lifecycle.ViewModel
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.api.LoginRequest
import com.ser210.finalproject.data.api.RetrofitClient
import com.ser210.finalproject.data.api.SignupRequest
import com.ser210.finalproject.data.entity.Friend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import retrofit2.HttpException
import java.io.IOException

//data class UIState(val user: User = createRandomUser(), val accounts: List<Account> = listOf(), var current_account_id: String = "", var email: String = "", var notification_enabled: Boolean = false) {
data class UIState(val user: User = createRandomUser(), val accounts: List<Account> = listOf(), var current_account_id: Int = -1, var email: String = "", var notification_enabled: Boolean = false) {

    private var is_transactions_cached: Boolean = false
    private var cached_transactions: List<Transaction> = listOf()

//    var current_account_id: String = ""

    fun getAllTransactions(): List<Transaction> {
        if (is_transactions_cached) {
            return cached_transactions
        }
        val all = mutableListOf<Transaction>()
        for (account in accounts) {
            runBlocking {
                all.addAll(account.getTransactions())
            }
        }
        is_transactions_cached = true
        cached_transactions = all;
        return all;
    }

    fun clearCaches() {
        is_transactions_cached = false;
    }

}

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow(UIState())
    val state = _state.asStateFlow()

//    val accounts: List<Account>
//        @Composable
//        get() = state.collectAsState().value.accounts

    fun addAccount(account: Account) {
        _state.update {
            val state = it.copy(it.user, listOf(*it.accounts.toTypedArray(), account))
            state.clearCaches()
            state
        }
    }

    fun setAccountId(id: Int) {
//    fun setAccountId(id: String) {
        _state.update {
            it.copy(current_account_id = id)
        }
    }

    fun setEmail(email: String) {
        _state.update {
            it.copy(email = email)
        }
    }

    fun setNotifications(enabled: Boolean) {
        _state.update {
            it.copy(notification_enabled = enabled)
        }
    }

    suspend fun addFriend(friend: Friend) {
//        RetrofitClient.api
    }

    suspend fun loginExists(email: String): Boolean {
        return try {
            RetrofitClient.api.account(email)
            true
        } catch (e: HttpException) {
            false
        } catch (e: IOException) {
            false
        };
    }

    suspend fun login(password: String): ErrorStatus {
        return try {
            val user = RetrofitClient.api.login(LoginRequest(_state.value.email, password))
            val accounts = RetrofitClient.api.listAccounts(user.id)
            _state.update {
                it.copy(
//                    user = User(user.name, user.id, user.number!!),
                    user = user.toUser(),
                    email = user.email,
                    accounts = accounts.map { account ->
//                        Account(account.id, accNum = account.accNum, cardNum = account.cardNum, routeNum = account.routeNum, name = account.name, bal = account.balance )
                        account.toAccount()
                    }
                )
            }
            ErrorStatus(true, "")
        } catch (e: HttpException) {
            ErrorStatus(
                false,
                if (e.code() == 401) "Invalid credentials" else "Login failed (${e.code()})"
            )
        } catch (e: IOException) {
            ErrorStatus(false, "Network error: ${e.message ?: "unreachable"}")
        }
    }

    suspend fun signup(username: String, password: String, number: String, dob: Long?): ErrorStatus {

        return try {
            val user = RetrofitClient.api.signup(SignupRequest(username, password, username, _state.value.email, number, dob))
            val accounts = RetrofitClient.api.listAccounts(user.id)

            _state.update {
                it.copy(
//                    user = User(user.name, user.id, user.number!!),
                    user = user.toUser(),
                    email = user.email,
                    accounts = accounts.map { account ->
                        account.toAccount()
//                        Account(account.id, accNum = account.accNum, cardNum = account.cardNum, routeNum = account.routeNum, name = account.name, bal = account.balance )
                    }
                )
            }
            ErrorStatus(true, "")
        } catch (e: HttpException) {
            ErrorStatus(
                false,
                if (e.code() == 401) "Invalid signup parameters" else "Login failed (${e.code()})"
            )
        } catch (e: IOException) {
            ErrorStatus(false, "Network error: ${e.message ?: "unreachable"}")
        }
    }

    suspend fun send_money(from_user_id: String, from_acc_id: String, to_user_id: String): ErrorStatus {
        return ErrorStatus(true, "")
    }

}