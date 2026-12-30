package com.hossamelrifaei.boks.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hossamelrifaei.boks.AppContainer
import kotlinx.serialization.Serializable

@Serializable
private object HomeRoute

@Serializable
private object ProfileRoute

@Serializable
private object PropertyListRoute

@Serializable
private data class PropertyRoute(val id: String)

/** Without an ID, the form adds a new property. */
@Serializable
private data class PropertyFormRoute(val id: String? = null)

@Composable
fun SignedInFlow(container: AppContainer) {
    val navigation = rememberNavController()

    fun open(route: Any) = navigation.navigate(route) { launchSingleTop = true }

    // Going back to a named screen, so a double tap cannot go back twice.
    NavHost(navigation, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                viewModel { HomeViewModel(container.home) },
                onProperties = { open(PropertyListRoute) },
                onProperty = { open(PropertyRoute(it)) },
                onProfile = { open(ProfileRoute) },
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                viewModel { ProfileViewModel(container.account) },
                onBack = { navigation.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<PropertyListRoute> {
            PropertyListScreen(
                viewModel { PropertyListViewModel(container.properties) },
                onAdd = { open(PropertyFormRoute()) },
                onOpen = { open(PropertyRoute(it)) },
                onBack = { navigation.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
        composable<PropertyRoute> { entry ->
            val id = entry.toRoute<PropertyRoute>().id
            // Opened from the list, or straight from the home screen.
            val leave = {
                navigation.popBackStack<PropertyListRoute>(inclusive = false) ||
                    navigation.popBackStack<HomeRoute>(inclusive = false)
            }
            PropertyScreen(
                viewModel { PropertyViewModel(container.properties, id) },
                onEdit = { open(PropertyFormRoute(id)) },
                onDeleted = { leave() },
                onBack = { leave() },
            )
        }
        composable<PropertyFormRoute> { entry ->
            val id = entry.toRoute<PropertyFormRoute>().id
            val close = {
                if (id == null) {
                    navigation.popBackStack<PropertyListRoute>(inclusive = false)
                } else {
                    navigation.popBackStack<PropertyRoute>(inclusive = false)
                }
            }
            PropertyFormScreen(
                viewModel { PropertyFormViewModel(container.properties, id) },
                isNew = id == null,
                onClose = { close() },
            )
        }
    }
}
