package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.onGoogleSignInClicked
import com.example.data.content.AppStrings.t
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PillChip
import com.example.ui.components.SectionLabel
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RoseAlert

@Composable
fun ProfileScreen(
    language: AppLanguage,
    isGuest: Boolean,
    profile: UserProfile?,
    plansCount: Int,
    reportsCount: Int,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpgradeToGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authError by remember { mutableStateOf<String?>(null) }

    val displayName = profile?.fullName?.ifBlank { "Future Explorer" } ?: "Future Explorer"
    val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }.ifBlank { "FM" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = t(language, "Personal Profile", "വ്യക്തിഗത പ്രൊഫൈൽ"),
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
        }

        item {
            GlassCard(
                highlighted = true,
                accentColor = CyanGlow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, NeonPurple)))
                            .border(2.dp, CyanGlow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Text(
                            text = "${profile?.currentStage ?: "10th Class"} · ${profile?.location?.ifBlank { "Kerala" } ?: "Kerala"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = (if (isGuest) AmberGold else EmeraldSuccess).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, (if (isGuest) AmberGold else EmeraldSuccess).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isGuest) Icons.Rounded.PhoneAndroid else Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = if (isGuest) AmberGold else EmeraldSuccess,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isGuest) t(language, "Guest · Local", "ഗസ്റ്റ് · ലോക്കൽ")
                                    else profile?.email ?: t(language, "Google Connected", "Google അക്കൗണ്ട്"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isGuest) AmberGold else EmeraldSuccess
                                )
                            }
                        }
                    }
                }
                if (!profile?.dreamHeadline.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "\"${profile!!.dreamHeadline}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyanGlow
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Text("$plansCount", style = MaterialTheme.typography.headlineMedium, color = CyanGlow)
                    Text(t(language, "Saved Plans", "പ്ലാനുകൾ"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Text("$reportsCount", style = MaterialTheme.typography.headlineMedium, color = NeonPurple)
                    Text(t(language, "AI Reports", "AI റിപ്പോർട്ട്"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
                GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Text("${profile?.age ?: 16}", style = MaterialTheme.typography.headlineMedium, color = EmeraldSuccess)
                    Text(t(language, "Age", "വയസ്സ്"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }
        }

        if (isGuest) {
            item {
                GlassCard(
                    highlighted = true,
                    accentColor = ElectricBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = t(language, "Sync Your Future to the Cloud", "ക്ലൗഡിലേക്ക് സിങ്ക് ചെയ്യൂ"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = t(
                            language,
                            "Sign in with Google to safely back up your plans across devices.",
                            "പ്ലാനുകൾ സുരക്ഷിതമായി ബാക്കപ്പ് ചെയ്യാൻ Google വഴി സൈൻ ഇൻ ചെയ്യൂ."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    if (authError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(authError!!, style = MaterialTheme.typography.bodySmall, color = RoseAlert)
                    }
                    Spacer(Modifier.height(10.dp))
                    GradientPrimaryButton(
                        text = t(language, "Connect Google Account", "Google അക്കൗണ്ട് ബന്ധിപ്പിക്കൂ"),
                        icon = Icons.Rounded.Login,
                        testTag = "profile_google_connect_btn",
                        onClick = {
                            authError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = onUpgradeToGoogle,
                                onAuthError = { authError = it },
                                scope = scope
                            )
                        }
                    )
                }
            }
        }

        item {
            ActionMenuRow(
                icon = Icons.Rounded.Edit,
                title = t(language, "Edit Personal Profile", "പ്രൊഫൈൽ എഡിറ്റ് ചെയ്യൂ"),
                subtitle = t(language, "Name, age, location, stage & motto", "പേര്, വയസ്സ്, സ്ഥലം, ലക്ഷ്യം"),
                onClick = onEditProfile
            )
        }
        item {
            ActionMenuRow(
                icon = Icons.Rounded.Settings,
                title = t(language, "Settings & Language", "സെറ്റിംഗ്സും ഭാഷയും"),
                subtitle = t(language, "English / Malayalam, notifications & theme", "മലയാളം / ഇംഗ്ലീഷ്, നോട്ടിഫിക്കേഷൻ"),
                onClick = onOpenSettings
            )
        }
        item {
            ActionMenuRow(
                icon = Icons.AutoMirrored.Rounded.Logout,
                title = if (isGuest) t(language, "Exit Guest Mode", "ഗസ്റ്റ് മോഡ് വിടുക")
                else t(language, "Sign Out", "സൈൻ ഔട്ട്"),
                subtitle = t(language, "Return to Welcome screen", "വെൽക്കം സ്ക്രീനിലേക്ക് മടങ്ങുക"),
                tint = RoseAlert,
                onClick = onSignOut
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    language: AppLanguage,
    initialProfile: UserProfile,
    onSave: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var fullName by remember(initialProfile) { mutableStateOf(initialProfile.fullName) }
    var ageStr by remember(initialProfile) { mutableStateOf(initialProfile.age.toString()) }
    var location by remember(initialProfile) { mutableStateOf(initialProfile.location) }
    var stage by remember(initialProfile) { mutableStateOf(initialProfile.currentStage) }
    var dreamHeadline by remember(initialProfile) { mutableStateOf(initialProfile.dreamHeadline) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edit_profile_screen")
    ) {
        SubScreenHeader(
            title = t(language, "Edit Profile", "പ്രൊഫൈൽ എഡിറ്റ്"),
            subtitle = t(language, "Personalize your Future Map identity", "വിവരങ്ങൾ അപ്ഡേറ്റ് ചെയ്യൂ"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(100) },
                    label = { Text(t(language, "Full Name", "പേര്")) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanGlow) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text(t(language, "Age", "വയസ്സ്")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.weight(0.35f)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it.take(100) },
                        label = { Text(t(language, "City / District", "സ്ഥലം")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.weight(0.65f)
                    )
                }
            }
            item {
                SectionLabel(t(language, "Current Stage", "ഇപ്പോഴത്തെ നില"), NeonPurple)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.stages.forEach { st ->
                        PillChip(
                            text = st.title(language),
                            selected = stage == st.id,
                            accentColor = NeonPurple,
                            onClick = { stage = st.id }
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = dreamHeadline,
                    onValueChange = { dreamHeadline = it.take(160) },
                    label = { Text(t(language, "Personal Future Motto", "ഭാവി മുദ്രാവാക്യം")) },
                    placeholder = { Text(t(language, "Your Life. Your Goals. Your Future.", "എന്റെ സ്വപ്ന ഭാവി")) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                GradientPrimaryButton(
                    text = t(language, "Save Profile", "പ്രൊഫൈൽ സേവ് ചെയ്യൂ"),
                    icon = Icons.Rounded.Save,
                    testTag = "save_profile_button",
                    onClick = {
                        onSave(
                            initialProfile.copy(
                                fullName = fullName.trim().ifBlank { "Future Explorer" },
                                age = (ageStr.toIntOrNull() ?: 16).coerceIn(5, 120),
                                location = location.trim().ifBlank { "Kerala" },
                                currentStage = stage,
                                dreamHeadline = dreamHeadline.trim(),
                                language = language.code
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    isGuest: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onToggleGlow: (Boolean) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onClearGuestData: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = settings.language
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen")
    ) {
        SubScreenHeader(
            title = t(lang, "Settings", "സെറ്റിംഗ്സ്"),
            subtitle = "FUTURE MAP · Futuristic Ideas",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(highlighted = true, accentColor = CyanGlow, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = CyanGlow)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(t(lang, "App Language", "ഭാഷ"), style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                Text(t(lang, "UI & AI reports", "ആപ്പും AI റിപ്പോർട്ടും"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            }
                        }
                        LanguageTogglePill(language = lang, onToggle = onLanguageChange)
                    }
                }
            }

            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = t(lang, "Futuristic Ambient Glow", "ആംബിയന്റ് ഗ്ലോ എഫക്റ്റ്"),
                    checked = settings.glowEffectsEnabled,
                    onCheckedChange = onToggleGlow
                )
            }
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.Save,
                    title = t(lang, "Auto-Save Answers", "ഉത്തരങ്ങൾ ഓട്ടോ-സേവ് ചെയ്യുക"),
                    checked = settings.autoSaveEnabled,
                    onCheckedChange = onToggleAutoSave
                )
            }
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = t(lang, "Goal Reminder Alerts", "ലക്ഷ്യ ഓർമ്മപ്പെടുത്തൽ"),
                    checked = settings.remindersEnabled,
                    onCheckedChange = onToggleReminders
                )
            }
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = t(lang, "Touch Haptics", "ഹാപ്റ്റിക് ഫീഡ്‌ബാക്ക്"),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics
                )
            }

            if (isGuest) {
                item {
                    ActionMenuRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = t(lang, "Clear Local Guest Data", "ഗസ്റ്റ് ഡാറ്റ മായ്ക്കുക"),
                        subtitle = t(lang, "Delete all plans stored on this device", "ഫോണിലെ എല്ലാ പ്ലാനുകളും നീക്കം ചെയ്യുക"),
                        tint = RoseAlert,
                        onClick = { confirmClear = true }
                    )
                }
            }

            item {
                ActionMenuRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    title = if (isGuest) t(lang, "Exit Guest Mode", "ഗസ്റ്റ് മോഡ് വിടുക")
                    else t(lang, "Sign Out", "സൈൻ ഔട്ട്"),
                    subtitle = "FUTURE MAP v1.0",
                    tint = RoseAlert,
                    onClick = onSignOut
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = GlassElevated,
            title = { Text(t(lang, "Clear Guest Data?", "ഡാറ്റ മായ്ക്കണോ?"), color = InkPrimary) },
            text = {
                Text(
                    t(lang, "All locally saved plans and reports on this phone will be removed.", "ഈ ഫോണിലെ എല്ലാ ഗസ്റ്റ് പ്ലാനുകളും നഷ്ടപ്പെടും."),
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearGuestData() }) {
                    Text(t(lang, "Delete", "മായ്ക്കുക"), color = RoseAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(t(lang, "Cancel", "റദ്ദാക്കുക"), color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = InkPrimary,
                    checkedTrackColor = ElectricBlue,
                    uncheckedTrackColor = GlassBorder
                )
            )
        }
    }
}

@Composable
private fun ActionMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color = CyanGlow,
    onClick: () -> Unit
) {
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (tint == RoseAlert) RoseAlert else InkPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
