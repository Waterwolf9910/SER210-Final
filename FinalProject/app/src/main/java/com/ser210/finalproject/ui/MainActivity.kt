package com.ser210.finalproject.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.R
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.pages.AccountPage
import com.ser210.finalproject.ui.pages.AllTransactionsPage
import com.ser210.finalproject.ui.pages.BudgetPage
import com.ser210.finalproject.ui.pages.EmailPage
import com.ser210.finalproject.ui.pages.LoginPage
import com.ser210.finalproject.ui.pages.MainMenuPage
import com.ser210.finalproject.ui.pages.SendPage
import com.ser210.finalproject.ui.pages.SignupPage
import com.ser210.finalproject.ui.pages.StartPage
import com.ser210.finalproject.ui.theme.FinalProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()

//            vm.addAccount(createRandomAccount())
//            vm.addAccount(createRandomAccount())
//            vm.addAccount(createRandomAccount())

            val nav = rememberNavController()
            FinalProjectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavHost(modifier = Modifier.padding(innerPadding), nav = nav, vm = vm)
                }
            }
        }
    }
}

@Composable
fun AppNavHost(modifier: Modifier = Modifier, nav: NavHostController, vm: MainViewModel) {

    NavHost(modifier = modifier, navController = nav, startDestination = AppDests.Start.name) {
        for (dest in AppDests.entries) {
            composable(dest.name) {
                dest.content(Modifier, nav, vm)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FinalProjectTheme {
        Greeting("Android")
    }
}

enum class AppDests(val title: String, @DrawableRes val icon: Int, val content: @Composable (modifier: Modifier, nav: NavController, vm: MainViewModel) -> Unit) {
    Start("Start", R.drawable.ic_launcher_background, content = { mod, nav, vm -> StartPage(mod, nav, vm) } ),
    MainMenu("MainMenu", R.drawable.ic_launcher_background, content = { mod, nav, vm -> MainMenuPage(mod, nav, vm) } ),

    // Login Stuffs
    Email("Email", R.drawable.ic_launcher_background, content = { mod, nav, vm -> EmailPage(mod, nav, vm) } ),
    Login("Login", R.drawable.ic_launcher_background, content = { mod, nav, vm -> LoginPage(mod, nav, vm) } ),
    Signup("Signup", R.drawable.ic_launcher_background, content = { mod, nav, vm -> SignupPage(mod, nav, vm) } ),

    // More Generalized Stuffs
    Account("Account", R.drawable.ic_launcher_background, content = { mod, nav, vm -> AccountPage(mod, nav, vm) } ),
    AllTransactions("AllTransactions", R.drawable.ic_launcher_background, content = { mod, nav, vm -> AllTransactionsPage(mod, nav, vm) } ),
    Budget("Budget", R.drawable.ic_launcher_background, content = { mod, nav, vm -> BudgetPage(mod, nav, vm) } ),
    Send("Send", R.drawable.ic_launcher_background, content = { mod, nav, vm -> SendPage(mod, nav, vm) } ),
}