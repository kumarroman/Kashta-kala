package com.kashtakala.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.kashtakala.assistant.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Portfolio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBG, titleContentColor = WoodDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Add New Project */ },
                containerColor = WoodDark,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CreamBG)
                .padding(16.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(portfolioItems) { item ->
                    PortfolioItemCard(item)
                }
            }
        }
    }
}

@Composable
fun PortfolioItemCard(item: PortfolioItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = WoodDark)
                Text(item.client, fontSize = 12.sp, color = WoodMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("$${item.cost}", fontWeight = FontWeight.Bold, color = OrangeAccent, fontSize = 14.sp)
            }
        }
    }
}

data class PortfolioItem(val title: String, val client: String, val cost: Int, val imageUrl: String)

val portfolioItems = listOf(
    PortfolioItem("L-Shaped Sofa", "Ahmed Ali", 3500, "https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&q=80&w=400"),
    PortfolioItem("Custom Kitchen", "Sarah Ibrahim", 8200, "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?auto=format&fit=crop&q=80&w=400"),
    PortfolioItem("Dining Set", "Waleed Khan", 2100, "https://images.unsplash.com/photo-1530018607912-eff2df114f11?auto=format&fit=crop&q=80&w=400"),
    PortfolioItem("Kids Bunk Bed", "Fatima", 1500, "https://images.unsplash.com/photo-1505693415958-4d5ec1706567?auto=format&fit=crop&q=80&w=400")
)
