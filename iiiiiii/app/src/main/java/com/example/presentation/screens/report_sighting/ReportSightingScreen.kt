package com.example.presentation.screens.report_sighting

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.components.AppTopBar
import com.example.presentation.components.SimilarityProgress
import com.example.presentation.viewmodel.AuthViewModel
import com.example.presentation.viewmodel.MissingPersonViewModel
import com.example.presentation.viewmodel.SightingUiState
import com.example.presentation.viewmodel.SightingViewModel
import com.example.ui.theme.MatchHigh
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate100
import com.example.utils.ImageUtils
import com.example.utils.LocationUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportSightingScreen(
    sightingViewModel: SightingViewModel,
    missingPersonViewModel: MissingPersonViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onViewMatches: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsState()
    val allCases by missingPersonViewModel.cases.collectAsState()
    val sightingState by sightingViewModel.uiState.collectAsState()

    val currentDateStr = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }
    val currentTimeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

    var description by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf(13.0827) }
    var longitude by remember { mutableStateOf(80.2707) }
    var date by remember { mutableStateOf(currentDateStr) }
    var time by remember { mutableStateOf(currentTimeStr) }
    var reporterContact by remember { mutableStateOf(currentUser?.phone ?: "+91 98400 12345") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLocating by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bmp = ImageUtils.uriToBitmap(context, it)
            selectedBitmap = bmp
            bmp?.let { b -> sightingViewModel.checkFace(b) }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val resized = ImageUtils.resizeBitmap(it, 1024)
            selectedBitmap = resized
            sightingViewModel.checkFace(resized)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Report a Sighting",
            showBackButton = true,
            onBackClick = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Photo Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sighted Person Photo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "AI will instantly scan database for potential matches",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Slate100)
                            .border(2.dp, PrimaryBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedBitmap != null) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Sighting Photo",
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera", fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery", fontSize = 13.sp)
                        }
                    }
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Observation Details *") },
                placeholder = { Text("Describe physical appearance, activity, accompanying persons...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sighting_desc_input")
            )

            // Location
            OutlinedTextField(
                value = locationName,
                onValueChange = { locationName = it },
                label = { Text("Sighting Location *") },
                placeholder = { Text("E.g., Central Railway Platform 4, Metro Station...") },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                isLocating = true
                                val coords = LocationUtils.getCurrentLocation(context)
                                latitude = coords.first
                                longitude = coords.second
                                if (locationName.isBlank()) {
                                    locationName = "Detected Location (${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)})"
                                }
                                isLocating = false
                            }
                        }
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.MyLocation, contentDescription = "Use GPS", tint = PrimaryBlue)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sighting_location_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = reporterContact,
                onValueChange = { reporterContact = it },
                label = { Text("Your Contact Number (for verification)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Submit Button
            Button(
                onClick = {
                    if (locationName.isBlank() || description.isBlank()) return@Button
                    sightingViewModel.submitSighting(
                        context = context,
                        description = description,
                        latitude = latitude,
                        longitude = longitude,
                        locationName = locationName,
                        date = date,
                        time = time,
                        bitmap = selectedBitmap,
                        reporterId = currentUser?.uid ?: "volunteer_anon",
                        reporterContact = reporterContact,
                        allCases = allCases
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_sighting_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = sightingState !is SightingUiState.Submitting
            ) {
                if (sightingState is SightingUiState.Submitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Submit Sighting & Run AI Match", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Success & Match Detection Dialog
    if (sightingState is SightingUiState.Success) {
        val successState = (sightingState as SightingUiState.Success)
        val topMatch = successState.matchesFound.firstOrNull()

        AlertDialog(
            onDismissRequest = {
                sightingViewModel.resetState()
                onViewMatches()
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (topMatch != null && topMatch.similarityScore >= 70) Icons.Default.Face else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (topMatch != null && topMatch.similarityScore >= 70) MatchHigh else PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (topMatch != null && topMatch.similarityScore >= 70) "AI Match Detected!" else "Sighting Submitted"
                    )
                }
            },
            text = {
                Column {
                    if (topMatch != null && topMatch.similarityScore >= 70) {
                        Text(
                            text = "Biometric Match: ${topMatch.personName} (${topMatch.personAge} yrs)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SimilarityProgress(score = topMatch.similarityScore)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Notification alert dispatched to investigators and family.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    } else {
                        Text("Thank you for contributing. Your sighting has been recorded and will be continually cross-referenced against all reports.")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sightingViewModel.resetState()
                        onViewMatches()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("View Match Results")
                }
            }
        )
    }
}
