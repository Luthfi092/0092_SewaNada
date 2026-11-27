package com.example.sewanada.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import com.example.sewanada.data.local.SessionState
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.admin.CategoriesScreen
import com.example.sewanada.ui.admin.UsersScreen
import com.example.sewanada.ui.auth.LoginScreen
import com.example.sewanada.ui.auth.RegisterScreen
import com.example.sewanada.ui.common.LoadingBox
import com.example.sewanada.ui.owner.IncomingScreen
import com.example.sewanada.ui.owner.ItemFormScreen
import com.example.sewanada.ui.owner.OwnerItemsScreen
import com.example.sewanada.ui.profile.ProfileScreen
import com.example.sewanada.ui.renter.*

/** Akar aplikasi: tampilan ditentukan oleh status sesi (Loading / LoggedOut / LoggedIn + peran). */
@Composable
fun AppRoot() {
    val session by ServiceLocator.tokens.session.collectAsState(initial = SessionState.Loading)
    when (val s = session) {
        SessionState.Loading -> LoadingBox()
        SessionState.LoggedOut -> AuthNav()
        is SessionState.LoggedIn -> MainNav(s)
    }
}

@Composable
private fun AuthNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "login") {
        composable("login") { LoginScreen(onRegister = { nav.navigate("register") }) }
        composable("register") { RegisterScreen(onBack = { nav.popBackStack() }) }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val renterTabs = listOf(
    Tab("home", "Beranda", Icons.Default.Home),
    Tab("history", "Riwayat", Icons.AutoMirrored.Filled.List),
    Tab("profile", "Profil", Icons.Default.Person)
)
private val ownerTabs = listOf(
    Tab("my_items", "Alat Saya", Icons.Default.Inventory2),
    Tab("incoming", "Pesanan", Icons.Default.Inbox),
    Tab("profile", "Profil", Icons.Default.Person)
)
private val adminTabs = listOf(
    Tab("categories", "Kategori", Icons.Default.Category),
    Tab("users", "Pengguna", Icons.Default.Group),
    Tab("profile", "Profil", Icons.Default.Person)
)

private fun titleFor(route: String?) = when (route) {
    "home" -> "SewaNada"
    "history" -> "Riwayat Sewa"
    "detail/{id}" -> "Detail Alat"
    "rent/{id}" -> "Sewa Alat"
    "my_items" -> "Alat Saya"
    "item_form/{id}" -> "Form Alat"
    "incoming" -> "Pesanan Masuk"
    "categories" -> "Kelola Kategori"
    "users" -> "Kelola Pengguna"
    "profile" -> "Profil"
    else -> "SewaNada"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainNav(s: SessionState.LoggedIn) {
    val nav = rememberNavController()
    val tabs = when (s.role) { "owner" -> ownerTabs; "admin" -> adminTabs; else -> renterTabs }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = tabs.any { it.route == route }
    val idArg = listOf(navArgument("id") { type = NavType.IntType })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleFor(route)) },
                navigationIcon = {
                    if (route != null && !showBar)
                        IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                }
            )
        },
        bottomBar = {
            if (showBar) NavigationBar {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = route == t.route,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(t.icon, t.label) }, label = { Text(t.label) }
                    )
                }
            }
        }
    ) { pad ->
        // Satu NavHost, tiga grafik navigasi: startDestination ditentukan oleh peran pengguna
        NavHost(nav, startDestination = s.role.takeIf { it == "owner" || it == "admin" } ?: "renter", modifier = Modifier.padding(pad)) {

            navigation(startDestination = "home", route = "renter") {
                composable("home") { HomeScreen(onOpen = { nav.navigate("detail/$it") }) }
                composable("history") { HistoryScreen() }
                composable("detail/{id}", idArg) { e ->
                    val id = e.arguments!!.getInt("id")
                    DetailScreen(id, s.userId, s.role, onRent = { nav.navigate("rent/$it") }, onBack = { nav.popBackStack() })
                }
                composable("rent/{id}", idArg) { e ->
                    RentFormScreen(e.arguments!!.getInt("id"), onDone = {
                        nav.navigate("history") { popUpTo("home") }
                    })
                }
            }

            navigation(startDestination = "my_items", route = "owner") {
                composable("my_items") {
                    OwnerItemsScreen(onAdd = { nav.navigate("item_form/0") }, onEdit = { nav.navigate("item_form/$it") })
                }
                composable("item_form/{id}", idArg) { e ->
                    ItemFormScreen(e.arguments!!.getInt("id"), onDone = { nav.popBackStack() })
                }
                composable("incoming") { IncomingScreen() }
            }

            navigation(startDestination = "categories", route = "admin") {
                composable("categories") { CategoriesScreen() }
                composable("users") { UsersScreen(selfId = s.userId) }
            }

            composable("profile") { ProfileScreen() }
        }
    }
}
