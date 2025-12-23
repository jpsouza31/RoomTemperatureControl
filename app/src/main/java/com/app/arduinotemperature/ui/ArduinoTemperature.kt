package com.app.arduinotemperature.ui
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.arduinotemperature.ui.availableDevices.AvailableDevicesScreen
import com.app.arduinotemperature.ui.home.HomeScreen

@Composable
fun ArduinoTemperature(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = "home",
    )
    {
        composable(
            route = "home",
        ) {
            HomeScreen(
                onConnectPressed = {
                    navController.navigate("availableDevicesScreen")
                }
            )
        }
        composable(
            route = "availableDevicesScreen",
        ) {
            AvailableDevicesScreen()
        }
    }
}