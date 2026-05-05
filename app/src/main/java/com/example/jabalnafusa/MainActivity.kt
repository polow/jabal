package com.example.jabalnafusa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.jabalnafusa.ui.MainScreen
import com.example.jabalnafusa.ui.ProductListScreen
import com.example.jabalnafusa.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val navController = rememberNavController()
            val viewModel: ProductViewModel = viewModel()

            NavHost(
                navController = navController,
                startDestination = "main"
            ) {

                composable("main") {
                    MainScreen(
                        context = this@MainActivity,
                        viewModel = viewModel,
                        onNavigateToProducts = {
                            navController.navigate("product_list")
                        }
                    )
                }

                composable("product_list") {
                    ProductListScreen()
                }
            }
        }
    }
}