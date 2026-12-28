package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.data.content.AppStrings.t
import com.example.data.model.AppLanguage
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    language: AppLanguage,
    onFinished: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        delay(1650L)
        onFinished()
    }

    val previewLogo = if (LocalInspectionMode.current) painterResource(R.drawable.ic_future_map_logo) else null

    AuroraBackground(glowEnabled = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(156.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .scale(pulseScale)
                        .alpha(glowAlpha * 0.4f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(CyanGlow.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                )
                AsyncImage(
                    model = R.drawable.ic_future_map_logo,
                    contentDescription = "Future Map Logo",
                    placeholder = previewLogo,
                    error = previewLogo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(108.dp)
                        .scale(pulseScale)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(CyanGlow, NeonPurple)),
                            RoundedCornerShape(28.dp)
                        )
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "FUTURE MAP",
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 2.5.sp,
                    fontSize = 32.sp
                ),
                color = InkPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = t(language, "Your Life. Your Goals. Your Future.", "നിങ്ങളുടെ ജീവിതം. ലക്ഷ്യങ്ങൾ. ഭാവി."),
                style = MaterialTheme.typography.titleMedium,
                color = CyanGlow,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = GlassSurface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, GlassBorderBright.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "FUTURISTIC IDEAS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = InkSecondary
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = CyanGlow,
                trackColor = GlassSurface,
                strokeWidth = 2.5.dp
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onGoogleAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_welcome_hero) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        AsyncImage(
            model = R.drawable.img_welcome_hero,
            contentDescription = "Futuristic pathway hero art",
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to VoidBlack.copy(alpha = 0.55f),
                        0.45f to VoidBlack.copy(alpha = 0.25f),
                        0.72f to VoidBlack.copy(alpha = 0.88f),
                        1f to VoidBlack
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "FUTURISTIC IDEAS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary.copy(alpha = 0.85f)
                    )
                }
                LanguageTogglePill(
                    language = language,
                    onToggle = onLanguageChange
                )
            }

            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElectricBlue.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = t(language, "AI-Powered Life Planner", "എ.ഐ ലൈഫ് പ്ലാനർ"),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "FUTURE MAP",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = InkPrimary
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = t(
                        language,
                        "Your Life. Your Goals. Your Future.",
                        "നിങ്ങളുടെ ജീവിതം. നിങ്ങളുടെ ലക്ഷ്യങ്ങൾ. നിങ്ങളുടെ ഭാവി."
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanGlow
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = t(
                        language,
                        "Plan your 10th class stream, career, dream lifestyle, financial targets & get personalized AI future reports in English & Malayalam.",
                        "പത്താം ക്ലാസ് സ്ട്രീം, കരിയർ, സ്വപ്ന ജീവിതശൈലി, സാമ്പത്തിക ലക്ഷ്യങ്ങൾ, വ്യക്തിഗത AI റിപ്പോർട്ടുകൾ എന്നിവ മലയാളത്തിലും ഇംഗ്ലീഷിലും പ്ലാൻ ചെയ്യൂ."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary.copy(alpha = 0.86f)
                )

                Spacer(Modifier.height(22.dp))

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoseAlert.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = InkPrimary,
                            strokeWidth = 2.5.dp
                        )
                    }
                } else {
                    GradientPrimaryButton(
                        text = t(language, "Sign in with Google", "Google ഉപയോഗിച്ച് സൈൻ ഇൻ"),
                        icon = Icons.Rounded.Login,
                        testTag = "google_sign_in_button",
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onGoogleAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassBorderBright.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassSurface.copy(alpha = 0.55f),
                        contentColor = InkPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("guest_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonOutline,
                        contentDescription = null,
                        tint = CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = t(language, "Continue as Guest (Offline)", "ഗസ്റ്റ് മോഡിൽ തുടരുക"),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = t(
                        language,
                        "Guest plans are saved on this phone. Sign in anytime to sync.",
                        "ഗസ്റ്റ് പ്ലാനുകൾ ഫോണിൽ സേവ് ചെയ്യപ്പെടും."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
