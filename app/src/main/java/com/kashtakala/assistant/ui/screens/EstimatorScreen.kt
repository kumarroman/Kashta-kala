package com.kashtakala.assistant.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kashtakala.assistant.ui.theme.*

import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.assistant.viewmodel.MainViewModel
import com.kashtakala.assistant.data.model.Quotation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstimatorScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    var length by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var laborCost by remember { mutableStateOf("") }
    var woodType by remember { mutableStateOf("Teak Wood") }
    var customerName by remember { mutableStateOf("") }
    
    val woodRates = mapOf("Teak Wood" to 150.0, "Oak Wood" to 120.0, "Walnut Wood" to 180.0, "Mahogany" to 160.0)
    
    val area = (length.toDoubleOrNull() ?: 0.0) * (width.toDoubleOrNull() ?: 0.0)
    val volume = area * (height.toDoubleOrNull() ?: 0.0)
    val materialCost = volume * (woodRates[woodType] ?: 0.0)
    val finalPrice = materialCost + (laborCost.toDoubleOrNull() ?: 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Material Estimator", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBG, titleContentColor = WoodDark)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { 
                    if (customerName.isNotEmpty()) {
                        viewModel.addQuotation(
                            Quotation(
                                customerName = customerName,
                                length = length.toDoubleOrNull() ?: 0.0,
                                width = width.toDoubleOrNull() ?: 0.0,
                                height = height.toDoubleOrNull() ?: 0.0,
                                woodType = woodType,
                                laborCost = laborCost.toDoubleOrNull() ?: 0.0,
                                materialCost = materialCost,
                                totalPrice = finalPrice
                            )
                        )
                        navController.popBackStack()
                    }
                },
                icon = { Icon(Icons.Default.Save, contentDescription = null) },
                text = { Text("Save Quote") },
                containerColor = WoodDark,
                contentColor = Color.White
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CreamBG)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Project Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = WoodDark)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        EstimatorField(value = length, onValueChange = { length = it }, label = "Length (ft)", modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(16.dp))
                        EstimatorField(value = width, onValueChange = { width = it }, label = "Width (ft)", modifier = Modifier.weight(1f))
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        EstimatorField(value = height, onValueChange = { height = it }, label = "Height (ft)", modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(16.dp))
                        EstimatorField(value = laborCost, onValueChange = { laborCost = it }, label = "Labor ($)", modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Wood Type", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        woodRates.keys.forEach { type ->
                            FilterChip(
                                selected = woodType == type,
                                onClick = { woodType = type },
                                label = { Text(type) },
                                modifier = Modifier.padding(end = 8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WoodDark,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = OrangeAccent)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Estimated Quote", color = Color.White.copy(alpha = 0.8f))
                    Text("$${String.format("%.2f", finalPrice)}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    ResultRow("Surface Area", "${String.format("%.2f", area)} sq.ft")
                    ResultRow("Volume", "${String.format("%.2f", volume)} cu.ft")
                    ResultRow("Material Cost", "$${String.format("%.2f", materialCost)}")
                    ResultRow("Labor Cost", "$${laborCost.ifEmpty { "0" }}")
                }
            }
        }
    }
}

@Composable
fun EstimatorField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.7f))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
