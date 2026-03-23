package org.delcom.blog.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import org.delcom.blog.helper.ConstHelper
import org.delcom.blog.ui.theme.*

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

private val navItems = listOf(
    BottomNavItem("Home", Icons.Default.Home, ConstHelper.Routes.HOME),
    BottomNavItem("Blog", Icons.Default.Article, ConstHelper.Routes.BLOG),
    BottomNavItem("Profile", Icons.Default.Person, ConstHelper.Routes.PROFILE),
)

@Composable
fun BottomNavBar(currentRoute: String, navController: NavHostController) {
    Surface(
        color = BlackSecondary,
        shadowElevation = 16.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = currentRoute == item.route
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.1f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "scale"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .scale(scale)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (!isSelected) {
                                navController.navigate(item.route) {
                                    popUpTo(ConstHelper.Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(
                            if (isSelected) Brush.linearGradient(listOf(Gold, GoldDark))
                            else Brush.linearGradient(listOf(BlackSurface, BlackSurface))
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, item.label, tint = if (isSelected) BlackPrimary else TextSecondary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.label, fontSize = 11.sp, color = if (isSelected) Gold else TextSecondary, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}