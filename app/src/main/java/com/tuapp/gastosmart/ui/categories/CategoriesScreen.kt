package com.tuapp.gastosmart.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.data.model.CustomCategory

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

@Composable
fun CategoriesScreen(onBack: () -> Unit, vm: CategoriesViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var showSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyBg)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = AccentTeal)
                }
                Column {
                    Text("Categorías", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Predeterminadas + las tuyas personalizadas", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // Default categories
            Text("Predeterminadas", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 200.dp)
            ) {
                items(vm.defaultCategories) { (name, emoji) ->
                    DefaultCategoryChip(name = name, emoji = emoji)
                }
            }

            HorizontalDivider(color = NavyCardLight)

            // Custom categories
            Text("Mis categorías (${state.customCategories.size})", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)

            if (state.customCategories.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        Text("Toca + para crear una categoría personalizada", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.customCategories, key = { it.id }) { cat ->
                        CustomCategoryChip(cat = cat, onDelete = { vm.deleteCategory(cat.id) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showSheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = AccentTeal, contentColor = Color(0xFF0A1628)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nueva categoría")
        }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showSheet) {
        AddCategorySheet(
            colors = vm.availableColors,
            emojis = vm.availableEmojis,
            onDismiss = { showSheet = false },
            onSave = { name, emoji, color -> vm.addCategory(name, emoji, color); showSheet = false }
        )
    }
}

@Composable
private fun DefaultCategoryChip(name: String, emoji: String) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = NavyCard)) {
        Column(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(name, fontSize = 11.sp, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun CustomCategoryChip(cat: CustomCategory, onDelete: () -> Unit) {
    val color = try { Color(android.graphics.Color.parseColor(cat.colorHex)) } catch (e: Exception) { AccentTeal }
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = NavyCard)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(10.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                    Text(cat.emoji, fontSize = 16.sp)
                }
                Text(cat.name, fontSize = 11.sp, color = TextPrimary, maxLines = 1)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).align(Alignment.TopEnd)) {
                Icon(Icons.Default.Close, null, tint = TextSecondary, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCategorySheet(
    colors: List<String>, emojis: List<String>,
    onDismiss: () -> Unit, onSave: (String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var name by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(emojis[0]) }
    var selectedColor by remember { mutableStateOf(colors[0]) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = NavyCard) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Nueva Categoría", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Nombre", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal, unfocusedBorderColor = NavyCardLight,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = AccentTeal))

            Text("Elige un emoji", fontSize = 13.sp, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(emojis) { emoji ->
                    Box(
                        modifier = Modifier.size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (emoji == selectedEmoji) NavyCardLight else Color.Transparent)
                            .border(1.dp, if (emoji == selectedEmoji) AccentTeal else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { selectedEmoji = emoji },
                        contentAlignment = Alignment.Center
                    ) { Text(emoji, fontSize = 22.sp) }
                }
            }

            Text("Elige un color", fontSize = 13.sp, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(colors) { hex ->
                    val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { AccentTeal }
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(c)
                            .then(if (hex == selectedColor) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                            .clickable { selectedColor = hex }
                    )
                }
            }

            Button(
                onClick = { if (name.isNotBlank()) onSave(name, selectedEmoji, selectedColor) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Crear Categoría", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
