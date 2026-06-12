package com.nutrilens.project.ui.screens.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.nutrilens.project.ui.theme.DarkGreen
import com.nutrilens.project.ui.theme.Gray
import com.nutrilens.project.ui.theme.LightGray
import com.nutrilens.project.ui.theme.LimeGreen
import com.nutrilens.project.ui.theme.White

data class RecipeCardData(
    val id: String,
    val name: String,
    val category: String,
    val time: Int,
    val calories: Int,
    val color: Color,
    val imageUrl: String? = null,
    val description: String = "",
    val portion: Int = 1,
    val ingredients: List<Pair<String, String>> = emptyList(),
    val steps: List<String> = emptyList()
)

private data class CategoryChip(
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val categoryValue: String?
)

private val categoryFilters = listOf(
    CategoryChip("Todos", Icons.Outlined.GridView, null),
    CategoryChip("Desayuno", Icons.Outlined.WbSunny, "Desayuno"),
    CategoryChip("Almuerzo", Icons.Outlined.Restaurant, "Almuerzo"),
    CategoryChip("Cena", Icons.Outlined.Bedtime, "Cena"),
    CategoryChip("Snacks", Icons.Outlined.LocalCafe, "Snacks"),
)

@Composable
fun RecipesScreen(
    token: String?,
    onRecipeClick: (String) -> Unit = {},
    recipeViewModel: RecipeViewModel = viewModel { RecipeViewModel() }
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(0) }

    val state = recipeViewModel.uiState

    LaunchedEffect(token) {
        if (state.recipes.isEmpty()) {
            recipeViewModel.fetchAllRecipes(token)
        }
    }

    val filteredRecipes = state.recipes.filter { recipe ->
        val selectedValue = categoryFilters.getOrNull(selectedCategory)?.categoryValue
        val matchesCategory = selectedValue == null || recipe.category == selectedValue
        val matchesSearch = searchQuery.isEmpty() ||
            recipe.name.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            }
            state.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.error!!,
                        fontSize = 14.sp,
                        color = Gray,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        top = 8.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Recetas",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    item {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = "Buscar recetas...",
                                    fontSize = 14.sp,
                                    color = Gray
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {}),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedContainerColor = LightGray,
                                unfocusedContainerColor = LightGray,
                                cursorColor = DarkGreen
                            )
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            categoryFilters.forEachIndexed { index, chip ->
                                val isSelected = selectedCategory == index
                                val bgModifier = if (isSelected) {
                                    Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(LimeGreen)
                                        .then(
                                            Modifier.shadow(
                                                elevation = 2.dp,
                                                shape = RoundedCornerShape(18.dp),
                                                ambientColor = androidx.compose.ui.graphics.Color(0x1A000000),
                                                spotColor = androidx.compose.ui.graphics.Color(0x1A000000)
                                            )
                                        )
                                } else {
                                    Modifier
                                }
                                Box(
                                    modifier = bgModifier
                                        .clickable { selectedCategory = index }
                                        .padding(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = chip.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) DarkGreen else Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = chip.name,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isSelected) DarkGreen else Gray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (filteredRecipes.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No se encontraron recetas",
                                    fontSize = 14.sp,
                                    color = Gray
                                )
                            }
                        }
                    } else {
                        items(filteredRecipes, key = { it.id }) { recipe ->
                            RecipeListItem(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeListItem(
    recipe: RecipeCardData,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0x33000000),
                spotColor = Color(0x3D000000)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(White)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    ambientColor = Color(0x26000000),
                    spotColor = Color(0x33000000)
                )
                .background(recipe.color)
        ) {
            if (recipe.imageUrl != null) {
                AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = recipe.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            if (recipe.imageUrl == null) {
                Icon(
                    imageVector = Icons.Outlined.Restaurant,
                    contentDescription = null,
                    tint = recipe.color.let { c ->
                        Color(
                            red = c.red.coerceAtLeast(0.3f),
                            green = c.green.coerceAtLeast(0.3f),
                            blue = c.blue.coerceAtLeast(0.3f),
                            alpha = 0.4f
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = recipe.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${recipe.time} min",
                        fontSize = 13.sp,
                        color = Gray
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Whatshot,
                        contentDescription = null,
                        tint = Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${recipe.calories} kcal",
                        fontSize = 13.sp,
                        color = Gray
                    )
                }
            }
        }
    }
}
