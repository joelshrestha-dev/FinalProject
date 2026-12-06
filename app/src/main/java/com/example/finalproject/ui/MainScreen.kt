package com.example.finalproject.ui

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import com.example.finalproject.R
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.finalproject.ui.nav.LinkList
import com.example.finalproject.ui.nav.NavGraph
import com.example.finalproject.ui.nav.NewLink
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterialScaffoldPaddingParameter", "UnusedMaterial3ScaffoldPaddingParameter")
@ExperimentalComposeUiApi
@ExperimentalFoundationApi
@Composable
fun MainScreen(darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val nav = rememberNavController()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawerState) {
                TextButton(onClick = onToggleTheme, modifier = Modifier.padding(16.dp)) {
                    Text(if (darkTheme) "Switch to light mode" else "Switch to dark mode")
                }

                TextButton(onClick = { /*TODO*/ }, modifier = Modifier.padding(16.dp)) {
                    Text("About")
                }
            }
        }
    ) {
        Scaffold(
            topBar = { TopBar(onOpenMenu = { scope.launch { drawerState.open() } }) },
            bottomBar = {
                if (!landscape) BottomBar(nav = nav)
            }
        ) { pv: PaddingValues ->
            NavGraph(nav, modifier = Modifier.padding(pv))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(onOpenMenu: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text("Link Correctional Facility") },
        navigationIcon = {
            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Filled.Menu, contentDescription = "Open menu")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onSecondary
        )
    )
}

@Composable
private fun BottomBar(
    nav: NavHostController
) {
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    NavigationBar() {
        NavigationBarItem(
            selected = currentDestination?.hasRoute(NewLink::class) ?: false,
            onClick = {
                nav.navigate(NewLink) {
                    launchSingleTop = true
                    popUpTo(NewLink)
                }
            },
            icon = {
                Icon(painterResource(R.drawable.ic_add), null)
            },
            label = {
                Text("New Link")
            }
        )

        NavigationBarItem(
            selected = currentDestination?.hasRoute(LinkList::class) ?: false,
            onClick = {
                nav.navigate(LinkList) {
                    launchSingleTop = true
                }
            },
            icon = {
                Icon(painterResource(R.drawable.ic_history), null)
            },
            label = {
                Text("Link History")
            }
        )

    }
}
