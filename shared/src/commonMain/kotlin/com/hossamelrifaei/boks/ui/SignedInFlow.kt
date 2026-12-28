package com.hossamelrifaei.boks.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hossamelrifaei.boks.AppContainer
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.app_title
import com.hossamelrifaei.boks.resources.home_text
import com.hossamelrifaei.boks.resources.my_properties
import com.hossamelrifaei.boks.resources.profile
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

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
            HomeScreen({ open(PropertyListRoute) }, { open(ProfileRoute) })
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
            val toList = { navigation.popBackStack<PropertyListRoute>(inclusive = false) }
            PropertyScreen(
                viewModel { PropertyViewModel(container.properties, id) },
                onEdit = { open(PropertyFormRoute(id)) },
                onDeleted = { toList() },
                onBack = { toList() },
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

@Composable
private fun HomeScreen(onProperties: () -> Unit, onProfile: () -> Unit) =
    FormPage(stringResource(Res.string.app_title)) {
        Text(stringResource(Res.string.home_text))
        MainButton(Res.string.my_properties, busy = false, onProperties)
        LinkButton(Res.string.profile, enabled = true, onProfile)
    }
