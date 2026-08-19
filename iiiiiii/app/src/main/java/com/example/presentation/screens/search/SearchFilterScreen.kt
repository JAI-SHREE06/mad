package com.example.presentation.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaseStatus
import com.example.presentation.components.AppTopBar
import com.example.presentation.components.CaseCard
import com.example.presentation.viewmodel.MissingPersonViewModel
import com.example.ui.theme.PrimaryBlue

@Composable
fun SearchFilterScreen(
    viewModel: MissingPersonViewModel,
    onNavigateBack: () -> Unit,
    onCaseClick: (String) -> Unit
) {
    val cases by viewModel.cases.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var selectedStatus by remember { mutableStateOf<CaseStatus?>(null) }
    var ageRange by remember { mutableStateOf(1f..80f) }

    val filtered = cases.filter { case ->
        val matchesQuery = searchQuery.isBlank() ||
                case.name.contains(searchQuery, ignoreCase = true) ||
                case.lastKnownLocation.contains(searchQuery, ignoreCase = true) ||
                case.description.contains(searchQuery, ignoreCase = true)

        val matchesGender = selectedGender == null || case.gender.equals(selectedGender, ignoreCase = true)
        val matchesStatus = selectedStatus == null || case.status == selectedStatus
        val matchesAge = case.age in ageRange.start.toInt()..ageRange.endInclusive.toInt()

        matchesQuery && matchesGender && matchesStatus && matchesAge
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Search & Multi-Filter",
            showBackButton = true,
            onBackClick = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search name, city, keywords...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_filter_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Gender Filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Gender:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf("All", "Male", "Female").forEach { g ->
                    val isSelected = (g == "All" && selectedGender == null) || (g == selectedGender)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedGender = if (g == "All") null else g },
                        label = { Text(g, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue.copy(alpha = 0.15f),
                            selectedLabelColor = PrimaryBlue
                        )
                    )
                }
            }

            // Age Range Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Age Range:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${ageRange.start.toInt()} - ${ageRange.endInclusive.toInt()} yrs", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
            RangeSlider(
                value = ageRange,
                onValueChange = { ageRange = it },
                valueRange = 0f..90f,
                steps = 18
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Results (${filtered.size} Cases)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered) { person ->
                    CaseCard(
                        person = person,
                        onClick = { onCaseClick(person.id) }
                    )
                }
            }
        }
    }
}
