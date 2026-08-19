package com.example.presentation.screens.report_person

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.presentation.components.AppTopBar
import com.example.presentation.viewmodel.AuthViewModel
import com.example.presentation.viewmodel.MissingPersonViewModel
import com.example.presentation.viewmodel.ReportUiState
import com.example.ui.theme.MatchHigh
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate100
import com.example.ui.theme.StatusReported
import com.example.utils.ImageUtils
import com.example.utils.LocationUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportMissingPersonScreen(
    missingPersonViewModel: MissingPersonViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsState()
    val reportState by missingPersonViewModel.reportState.collectAsState()

    var name by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var isGenderDropdownExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf(13.0827) }
    var longitude by remember { mutableStateOf(80.2707) }
    var dateLastSeen by remember { mutableStateOf("Today") }
    var contact by remember { mutableStateOf(currentUser?.phone ?: "") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var createdCaseId by remember { mutableStateOf("") }

    val genderOptions = listOf("Male", "Female", "Other")

    // Image Picker & Camera Launchers
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bmp = ImageUtils.uriToBitmap(context, it)
            selectedBitmap = bmp
            bmp?.let { b -> missingPersonViewModel.checkFace(b) }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val resized = ImageUtils.resizeBitmap(it, 1024)
            selectedBitmap = resized
            missingPersonViewModel.checkFace(resized)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.report_missing_person),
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

            // Photo Selection Card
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
                        text = stringResource(R.string.recent_photo_required),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.ai_biometrics_info),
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
                                contentDescription = stringResource(R.string.selected_photo),
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.camera), fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.gallery), fontSize = 13.sp)
                        }
                    }

                    // Face check state feedback
                    when (reportState) {
                        is ReportUiState.ProcessingFace -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.analyzing_face), fontSize = 12.sp, color = PrimaryBlue)
                            }
                        }
                        is ReportUiState.FaceCheckDone -> {
                            val res = (reportState as ReportUiState.FaceCheckDone).result
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (res.faceDetected) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (res.faceDetected) MatchHigh else StatusReported,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val displayMessage = if (res.message == "No clear face detected. Please provide a clear face photo.") {
                                    stringResource(R.string.no_face_error)
                                } else {
                                    res.message
                                }
                                Text(
                                    text = displayMessage,
                                    fontSize = 12.sp,
                                    color = if (res.faceDetected) MatchHigh else StatusReported,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }

            // Person Information Fields
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.full_name_required)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { if (it.all { c -> c.isDigit() }) ageStr = it },
                    label = { Text(stringResource(R.string.age_required)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("report_age_input")
                )

                ExposedDropdownMenuBox(
                    expanded = isGenderDropdownExpanded,
                    onExpandedChange = { isGenderDropdownExpanded = !isGenderDropdownExpanded },
                    modifier = Modifier.weight(1.2f)
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.gender)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGenderDropdownExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = isGenderDropdownExpanded,
                        onDismissRequest = { isGenderDropdownExpanded = false }
                    ) {
                        genderOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    gender = opt
                                    isGenderDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.description_required)) },
                placeholder = { Text("E.g., Wearing blue shirt, black pants, scar on forehead") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_desc_input")
            )

            // Location with GPS auto-fill
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(stringResource(R.string.location_required)) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                isLocating = true
                                val coords = LocationUtils.getCurrentLocation(context)
                                latitude = coords.first
                                longitude = coords.second
                                if (location.isBlank()) {
                                    location = "Current GPS Coordinates (${String.format(java.util.Locale.US, "%.4f", latitude)}, ${String.format(java.util.Locale.US, "%.4f", longitude)})"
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
                    .testTag("report_location_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dateLastSeen,
                    onValueChange = { dateLastSeen = it },
                    label = { Text(stringResource(R.string.date_last_seen_required)) },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text(stringResource(R.string.contact_required)) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Error display
            if (reportState is ReportUiState.Error) {
                Text(
                    text = (reportState as ReportUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Submit Button
            Button(
                onClick = {
                    val parsedAge = ageStr.toIntOrNull() ?: 0
                    if (name.isBlank() || parsedAge <= 0 || location.isBlank() || contact.isBlank()) {
                        return@Button
                    }
                    missingPersonViewModel.submitMissingPerson(
                        name = name,
                        age = parsedAge,
                        gender = gender,
                        description = description,
                        location = location,
                        latitude = latitude,
                        longitude = longitude,
                        dateLastSeen = dateLastSeen,
                        contact = contact,
                        bitmap = selectedBitmap,
                        reporterId = currentUser?.uid ?: "user_anonymous",
                        reporterName = currentUser?.name ?: "Concerned Citizen"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_report_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = reportState !is ReportUiState.Uploading
            ) {
                if (reportState is ReportUiState.Uploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(stringResource(R.string.submit_report), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Duplicate Detection Alert Dialog
    if (reportState is ReportUiState.DuplicateWarning) {
        val warning = (reportState as ReportUiState.DuplicateWarning)
        val dup = warning.duplicateResult
        AlertDialog(
            onDismissRequest = { missingPersonViewModel.resetReportState() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = StatusReported)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Possible Duplicate Detected")
                }
            },
            text = {
                Column {
                    Text(
                        text = "Our AI detected high similarity (${dup.similarityScore}%) with an existing registered case: \"${dup.existingCase?.name}\".",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    dup.matchedFactors.forEach { factor ->
                        Text("• $factor", fontSize = 12.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Would you like to view the existing case or proceed with creating a new report?", fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = warning.pendingPerson
                        missingPersonViewModel.submitMissingPerson(
                            name = p.name,
                            age = p.age,
                            gender = p.gender,
                            description = p.description,
                            location = p.lastKnownLocation,
                            latitude = p.latitude,
                            longitude = p.longitude,
                            dateLastSeen = p.dateLastSeen,
                            contact = p.contactNumber,
                            bitmap = selectedBitmap,
                            reporterId = p.reportedBy,
                            reporterName = p.reporterName,
                            forceSubmit = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Proceed Anyway")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        missingPersonViewModel.resetReportState()
                        dup.existingCase?.id?.let { onSuccess(it) }
                    }
                ) {
                    Text("View Existing Case")
                }
            }
        )
    }

    // Success Dialog
    if (reportState is ReportUiState.Success) {
        val created = (reportState as ReportUiState.Success).person
        AlertDialog(
            onDismissRequest = {
                missingPersonViewModel.resetReportState()
                onSuccess(created.id)
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchHigh)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Report Registered Successfully")
                }
            },
            text = {
                Text("Case for ${created.name} has been broadcast to nearby emergency network and AI matching engine.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        missingPersonViewModel.resetReportState()
                        onSuccess(created.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Track Case")
                }
            }
        )
    }
}
