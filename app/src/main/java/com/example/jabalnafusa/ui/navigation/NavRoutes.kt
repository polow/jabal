package com.example.jabalnafusa.ui.navigation

sealed class NavRoutes(val route: String) {
    object Main : NavRoutes("main")
    object ProductList : NavRoutes("product_list")
}