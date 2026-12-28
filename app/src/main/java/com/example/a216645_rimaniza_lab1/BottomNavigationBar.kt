
package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NavDark = Color(0xFF581838)
private val NavBerry = Color(0xFF8A3158)
private val NavCard = Color(0xFFA94770)
private val NavPink = Color(0xFFFF8DB5)
private val NavLight = Color(0xFFFFE8F0)
private val NavText = Color(0xFFFFD5E3)


// =====================================
// BOTTOM NAVIGATION ITEM MODEL
// =====================================

private data class LunaNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)


// =====================================
// BOTTOM NAVIGATION BAR
// =====================================

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {

    val navigationItems = listOf(

        LunaNavItem(
            route = "today",
            label = "Today",
            icon = Icons.Default.Home
        ),

        LunaNavItem(
            route = "calendar",
            label = "Calendar",
            icon = Icons.Default.DateRange
        ),

        LunaNavItem(
            route = "add",
            label = "Add",
            icon = Icons.Default.AddCircle
        ),

        LunaNavItem(
            route = "selfcare",
            label = "Self Care",
            icon = Icons.Default.Favorite
        ),

        LunaNavItem(
            route = "logs",
            label = "Mine",
            icon = Icons.Default.Person
        )
    )


    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = NavDark,
        contentColor = NavLight,
        tonalElevation = 0.dp
    ) {

        navigationItems.forEach { item ->

            val isSelected =
                currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,

                onClick = {

                    onNavigate(item.route)
                },

                icon = {

                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,

                        modifier = Modifier.size(

                            if (item.route == "add") {
                                30.dp
                            } else {
                                24.dp
                            }
                        )
                    )
                },

                label = {

                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        maxLines = 1,

                        fontWeight =
                            if (isSelected) {

                                FontWeight.Bold

                            } else {

                                FontWeight.Normal
                            }
                    )
                },

                alwaysShowLabel = true,

                colors =
                    NavigationBarItemDefaults.colors(

                        selectedIconColor =
                            NavDark,

                        selectedTextColor =
                            NavPink,

                        indicatorColor =
                            NavPink,

                        unselectedIconColor =
                            if (item.route == "add") {

                                NavPink

                            } else {

                                NavLight
                            },

                        unselectedTextColor =
                            NavText
                    )
            )
        }
    }
}
