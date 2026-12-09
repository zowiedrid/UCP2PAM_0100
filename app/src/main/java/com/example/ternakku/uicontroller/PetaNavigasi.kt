package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repositori.AplikasiTernakKU
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister

@Composable
fun TernakKUApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val aplikasi = context.applicationContext as AplikasiTernakKU
    val isLoggedIn = remember { aplikasi.container.repositoryAuth.isLoggedIn() }

    val startDestination = if (isLoggedIn) DestinasiHome.route else DestinasiLogin.route

    fun logoutAndNavigateToLogin() {
        aplikasi.container.repositoryAuth.logout()
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onSessionExpiredOrLogout = {
                    logoutAndNavigateToLogin()
                }
            )
        }

        composable(DestinasiEntry.route) {
            HalamanEntry(
                navigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = {
                    logoutAndNavigateToLogin()
                }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanDetail(
                onEditClick = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                },
                navigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = {
                    logoutAndNavigateToLogin()
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanEdit(
                navigateBack = {
                    navController.popBackStack()
                },
                onUnauthorized = {
                    logoutAndNavigateToLogin()
                }
            )
        }
    }
}
