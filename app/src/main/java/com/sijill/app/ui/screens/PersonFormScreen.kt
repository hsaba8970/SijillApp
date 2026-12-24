package com.sijill.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sijill.app.data.PersonRecord
import com.sijill.app.data.PhotoStorage
import com.sijill.app.ui.components.PersonAvatar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonFormScreen(
    existingRecord: PersonRecord?,
    onBackClick: () -> Unit,
    onSave: (PersonRecord) -> Unit
) {
    val context = LocalContext.current
    val isEdit = existingRecord != null

    var fullName by remember { mutableStateOf("") }
    var nationality by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var governorate by remember { mutableStateOf("") }
    var charge by remember { mutableStateOf("") }
    var entryDate by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showReleaseDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(existingRecord?.id) {
        if (existingRecord != null) {
            fullName = existingRecord.fullName
            nationality = existingRecord.nationality
            ageText = existingRecord.age.toString()
            address = existingRecord.address
            governorate = existingRecord.governorate
            charge = existingRecord.charge
            entryDate = existingRecord.entryDate
            releaseDate = existingRecord.releaseDate
            photoPath = existingRecord.photoPath
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = PhotoStorage.copyUriToInternalStorage(context, uri)
            if (savedPath != null) {
                if (photoPath != null && photoPath != existingRecord?.photoPath) {
                    PhotoStorage.deletePhoto(photoPath)
                }
                photoPath = savedPath
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEdit) "تعديل السجل" else "إضافة سجل جديد",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Photo picker area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    PersonAvatar(
                        photoPath = photoPath,
                        contentDescription = "صورة الشخص",
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 18.dp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoPath == null) "اختيار صورة" else "تغيير الصورة")
                    }

                    if (photoPath != null) {
                        TextButton(onClick = { photoPath = null }) {
                            Text("إزالة", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMessage = null },
                label = { Text("الاسم الرباعي *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nationality,
                    onValueChange = { nationality = it; errorMessage = null },
                    label = { Text("الجنسية *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = ageText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 3) {
                            ageText = input
                            errorMessage = null
                        }
                    },
                    label = { Text("العمر *") },
                    modifier = Modifier.weight(0.6f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = governorate,
                onValueChange = { governorate = it; errorMessage = null },
                label = { Text("المحافظة *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it; errorMessage = null },
                label = { Text("السكن *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = charge,
                onValueChange = { charge = it; errorMessage = null },
                label = { Text("التهمة *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Entry date field with DatePicker
            OutlinedTextField(
                value = entryDate,
                onValueChange = { entryDate = it; errorMessage = null },
                label = { Text("تاريخ الدخول للسجن *") },
                placeholder = { Text("YYYY/MM/DD") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { showEntryDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "اختر تاريخ الدخول")
                    }
                },
                shape = RoundedCornerShape(12.dp)
            )

            // Release date field with DatePicker
            OutlinedTextField(
                value = releaseDate,
                onValueChange = { releaseDate = it },
                label = { Text("تاريخ الخروج (اختياري)") },
                placeholder = { Text("اتركه فارغاً إذا كان لا يزال محتجزاً") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    Row {
                        if (releaseDate.isNotEmpty()) {
                            IconButton(onClick = { releaseDate = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "مسح")
                            }
                        }
                        IconButton(onClick = { showReleaseDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "اختر تاريخ الخروج")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val age = ageText.toIntOrNull()
                    when {
                        fullName.isBlank() -> errorMessage = "يرجى إدخال الاسم الرباعي"
                        nationality.isBlank() -> errorMessage = "يرجى إدخال الجنسية"
                        age == null || age <= 0 -> errorMessage = "يرجى إدخال عمر صحيح"
                        governorate.isBlank() -> errorMessage = "يرجى إدخال المحافظة"
                        address.isBlank() -> errorMessage = "يرجى إدخال السكن"
                        charge.isBlank() -> errorMessage = "يرجى إدخال التهمة"
                        entryDate.isBlank() -> errorMessage = "يرجى إدخال تاريخ الدخول"
                        else -> {
                            val record = PersonRecord(
                                id = existingRecord?.id ?: 0L,
                                fullName = fullName.trim(),
                                nationality = nationality.trim(),
                                age = age,
                                address = address.trim(),
                                governorate = governorate.trim(),
                                charge = charge.trim(),
                                entryDate = entryDate.trim(),
                                releaseDate = releaseDate.trim(),
                                photoPath = photoPath,
                                createdAt = existingRecord?.createdAt ?: System.currentTimeMillis()
                            )
                            onSave(record)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEdit) "حفظ التعديلات" else "حفظ السجل",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showEntryDatePicker) {
        DatePickerModal(
            onDateSelected = { formatted ->
                entryDate = formatted
                errorMessage = null
            },
            onDismiss = { showEntryDatePicker = false }
        )
    }

    if (showReleaseDatePicker) {
        DatePickerModal(
            onDateSelected = { formatted ->
                releaseDate = formatted
            },
            onDismiss = { showReleaseDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        onDateSelected(formatter.format(Date(millis)))
                    }
                    onDismiss()
                }
            ) {
                Text("تأكيد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
