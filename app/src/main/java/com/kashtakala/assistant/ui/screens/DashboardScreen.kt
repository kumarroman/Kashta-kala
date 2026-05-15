package com.kashtakala.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.kashtakala.assistant.ui.theme.*

@Composable
fun DashboardScreen(navController: NavController) {
    Scaffold(
        bottomBar = { KashtaKalaBottomBar(navController) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CreamBG)
                .padding(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Ahlan,", color = WoodMedium, fontSize = 16.sp)
                        Text("Rajesh Akki", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = WoodDark)
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(WoodLight)
                    ) {
                        Icon(
                            Icons.Default.Person, 
                            contentDescription = null, 
                            modifier = Modifier.align(Alignment.Center),
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WoodDark)
                ) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Column {
                            Text("Total Projects", color = Color.White.copy(alpha = 0.7f))
                            Text("24 Completed", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { navController.navigate("portfolio") },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("View Portfolio")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = WoodDark)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    QuickActionCard("Estimator", Icons.Default.Calculate, OrangeAccent) { navController.navigate("estimator") }
                    QuickActionCard("Catalog", Icons.Default.Collections, WoodMedium) { navController.navigate("catalog") }
                    QuickActionCard("Portfolio", Icons.Default.Work, WoodDark) { navController.navigate("portfolio") }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Text("Featured Designs", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = WoodDark)
                Spacer(modifier = Modifier.height(12.dp))
            }

            items(featuredDesigns) { design ->
                FeaturedDesignCard(design) {
                    navController.navigate("catalog")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WoodLight.copy(alpha = 0.1f)),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(OrangeAccent, WoodDark)))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = OrangeAccent)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Smart Material Hub", fontWeight = FontWeight.Bold, color = WoodDark)
                            Text("AI suggests using Walnut wood for a luxury finish this season.", fontSize = 12.sp, color = WoodMedium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun QuickActionCard(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = WoodDark)
        }
    }
}

@Composable
fun FeaturedDesignCard(design: DesignItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = design.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(design.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = WoodDark)
                Text(design.category, fontSize = 14.sp, color = WoodMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(16.dp))
                    Text(" 4.8", fontSize = 14.sp, color = WoodMedium)
                }
            }
        }
    }
}

@Composable
fun KashtaKalaBottomBar(navController: NavController) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = WoodDark
    ) {
        val currentRoute = "dashboard" // Simplified for logic
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = currentRoute == "dashboard",
            onClick = { navController.navigate("dashboard") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
            label = { Text("Catalog") },
            selected = false,
            onClick = { navController.navigate("catalog") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
            label = { Text("Estimator") },
            selected = false,
            onClick = { navController.navigate("estimator") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Portfolio") },
            selected = false,
            onClick = { navController.navigate("portfolio") }
        )
    }
}

data class DesignItem(val name: String, val category: String, val imageUrl: String)

val featuredDesigns = listOf(
    DesignItem("Modern Walnut Sofa", "Sofas", "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&q=80&w=400"),
    DesignItem("Scandinavian Bed", "Beds", "https://images.unsplash.com/photo-1505693314120-0d443867891c?auto=format&fit=crop&q=80&w=400"),
    DesignItem("Rustic Oak Cabinet", "Cabinets", "https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&q=80&w=400")
)
