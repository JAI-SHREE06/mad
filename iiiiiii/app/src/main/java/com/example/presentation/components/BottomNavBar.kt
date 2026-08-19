package com.example.presentation.components

import androidx.compose.foundation.border
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.navigation.BottomNavItems
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.OnSecondaryPurpleContainer
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryPurpleContainer
import com.example.ui.theme.SurfaceVariantLight

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .testTag("bottom_nav_bar")
            .drawBehind {
                drawLine(
                    color = NeutralBorder.copy(alpha = 0.5f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            },
        containerColor = SurfaceVariantLight,
        tonalElevation = 0.dp
    ) {
        BottomNavItems.forEach { screen ->
            val isSelected = currentRoute == screen.route

            NavigationBarItem(
                icon = {
                    screen.icon?.let {
                        Icon(imageVector = it, contentDescription = screen.title)
                    }
                },
                label = {
                    Text(
                        text = screen.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                selected = isSelected,
                onClick = { onNavigateToRoute(screen.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OnSecondaryPurpleContainer,
                    selectedTextColor = OnSecondaryPurpleContainer,
                    indicatorColor = SecondaryPurpleContainer,
                    unselectedIconColor = Color(0xFF49454F),
                    unselectedTextColor = Color(0xFF49454F)
                ),
                modifier = Modifier.testTag("nav_item_${screen.route}")
            )
        }
    }
}
