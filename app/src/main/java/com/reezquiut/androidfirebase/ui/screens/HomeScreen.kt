package com.reezquiut.androidfirebase.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.reezquiut.androidfirebase.ui.screens.home.ContactsScreen
import com.reezquiut.androidfirebase.ui.screens.home.NotesScreen
import com.reezquiut.androidfirebase.utils.AnalyticsManager
import com.reezquiut.androidfirebase.utils.AuthManager

/** Pestañas de la barra inferior de Inicio. */
private enum class HomeTab(val route: String, val title: String, val icon: ImageVector) {
    Contacts("contacts", "Contactos", Icons.Default.Person),
    Notes("notes", "Notas", Icons.AutoMirrored.Filled.List)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(analytics: AnalyticsManager, auth: AuthManager, onLogout: () -> Unit) {
    val user = auth.getCurrentUser()
    val tabsNavController = rememberNavController()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val userLabel = when {
        user == null -> "Sin sesión"
        user.isAnonymous -> "Invitado"
        // Con Google se muestra el nombre de la cuenta; con correo, el correo
        else -> user.displayName?.takeIf { it.isNotBlank() } ?: user.email ?: "Usuario"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Bienvenidx", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = userLabel,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        bottomBar = {
            HomeBottomBar(navController = tabsNavController, analytics = analytics)
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = tabsNavController,
                startDestination = HomeTab.Contacts.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(HomeTab.Contacts.route) { ContactsScreen() }
                composable(HomeTab.Notes.route) { NotesScreen() }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                showLogoutDialog = false
                analytics.logButtonClicked("cerrar_sesion")
                scope.launch {
                    auth.signOut(context)
                    onLogout()
                }
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun HomeBottomBar(navController: NavHostController, analytics: AnalyticsManager) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        HomeTab.entries.forEach { tab ->
            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (selected) return@NavigationBarItem
                    analytics.logScreenView(tab.route)
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.title) }
            )
        }
    }
}

@Composable
private fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar sesión") },
        text = { Text("¿Estás seguro de que deseas cerrar sesión?") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Aceptar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
