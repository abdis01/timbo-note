package com.timbo.note.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.BuildConfig
import com.timbo.note.domain.util.ThemeMode
import com.timbo.note.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val shakeEnabled by viewModel.shakeEnabled.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val defaultFont by viewModel.defaultFont.collectAsState()

    val scope = rememberCoroutineScope()
    var showNameDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = TimboTitle) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showNameDialog = true }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile?.name?.take(1)?.uppercase() ?: "Y",
                        style = TimboTitle.copy(fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = profile?.name ?: "You",
                        style = TimboTitle.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text("Local profile · tap to rename", style = TimboCaption.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }

            SectionLabel("Appearance")

            SettingRow(
                title = "Theme",
                value = when (themeMode) {
                    ThemeMode.SYSTEM -> "System"
                    ThemeMode.LIGHT -> "Light"
                    ThemeMode.DARK -> "Dark"
                },
                onClick = { showThemeDialog = true }
            )

            SettingRow(
                title = "Font",
                value = defaultFont,
                onClick = { showFontDialog = true }
            )

            SectionLabel("Capture")

            SwitchRow(
                title = "Shake to capture",
                description = "Open a blank note when you shake your phone",
                checked = shakeEnabled,
                onCheckedChange = viewModel::setShakeEnabled
            )

            SwitchRow(
                title = "Notifications",
                description = "Reminders and alarm notifications",
                checked = notificationsEnabled,
                onCheckedChange = viewModel::setNotificationsEnabled
            )

            SectionLabel("About")

            SettingRow(title = "Version", value = BuildConfig.VERSION_NAME)
            SettingRow(title = "License", value = "MIT")

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Timbo Note is free and open source. Your notes stay on this device.",
                style = TimboCaption.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Clear all data",
                style = TimboBody.copy(color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showClearDialog = true }
                    .padding(vertical = 12.dp)
            )

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showNameDialog) {
        var name by remember { mutableStateOf(profile?.name ?: "") }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Your name", style = TimboTitle) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Display name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateName(name)
                    showNameDialog = false
                }) { Text("Save", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Theme", style = TimboTitle) },
            text = {
                Column {
                    ThemeOption("System", "Follow your phone", themeMode == ThemeMode.SYSTEM) {
                        viewModel.setThemeMode(ThemeMode.SYSTEM)
                        showThemeDialog = false
                    }
                    ThemeOption("Light", "Warm paper", themeMode == ThemeMode.LIGHT) {
                        viewModel.setThemeMode(ThemeMode.LIGHT)
                        showThemeDialog = false
                    }
                    ThemeOption("Dark", "Deep green", themeMode == ThemeMode.DARK) {
                        viewModel.setThemeMode(ThemeMode.DARK)
                        showThemeDialog = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Done") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Font", style = TimboTitle) },
            text = {
                Column {
                    ThemeOption("Inter", "Clean sans-serif", defaultFont == "Inter") {
                        viewModel.setDefaultFont("Inter")
                        TimboFont.family = InterFamily
                        showFontDialog = false
                    }
                    ThemeOption("Caveat", "Handwritten", defaultFont == "Caveat") {
                        viewModel.setDefaultFont("Caveat")
                        TimboFont.family = CaveatFamily
                        showFontDialog = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) { Text("Done") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all data?", style = TimboTitle) },
            text = { Text("This deletes every note, folder and AI chat on this device. It cannot be undone.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    scope.launch { viewModel.clearAllData() }
                }) { Text("Delete everything", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = TimboCaption.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 28.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingRow(title: String, value: String, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = TimboBody)
        Text(value, style = TimboBody.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = TimboBody)
            Text(description, style = TimboCaption.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
        Spacer(Modifier.width(16.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ThemeOption(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = TimboBody)
            Text(description, style = TimboCaption.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
