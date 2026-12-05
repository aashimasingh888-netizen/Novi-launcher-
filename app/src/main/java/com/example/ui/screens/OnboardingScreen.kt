package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.DefaultWidgetFactory
import com.example.domain.model.ExperienceId
import com.example.domain.model.IconShape
import com.example.domain.model.ThemeDnaProfile
import com.example.domain.model.WallpaperType
import com.example.domain.model.shapeForIcon
import com.example.ui.components.NovaCustomWidgetCard
import com.example.ui.components.NovaWallpaperBackground

@Composable
fun OnboardingScreen(
    activeProfile: ThemeDnaProfile,
    isDefaultHome: Boolean,
    onSelectExperience: (String) -> Unit,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0..7 (8 steps)
    val totalSteps = 8
    val accent = Color(activeProfile.accentColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top Progress & Skip Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(totalSteps) { idx ->
                        Box(
                            modifier = Modifier
                                .size(width = if (idx == step) 22.dp else 8.dp, height = 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step) accent
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                )
                        )
                    }
                }
                TextButton(onClick = onFinish, modifier = Modifier.testTag("onboarding_skip_button")) {
                    Text("Skip", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animated Step Body
            AnimatedContent(
                targetState = step,
                label = "onboarding_step",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                when (currentStep) {
                    0 -> StepWelcome(accent)
                    1 -> StepExplainDefaultLauncher(accent)
                    2 -> StepSetDefaultHome(isDefaultHome, accent, onRequestDefaultHome)
                    3 -> StepSelectExperience(activeProfile.experienceId, accent, onSelectExperience)
                    4 -> StepChooseWallpaper(activeProfile, accent, onUpdateProfile)
                    5 -> StepCustomizeIcons(activeProfile, accent, onUpdateProfile)
                    6 -> StepIntroduceWidgets(activeProfile)
                    else -> StepReadyToEnter(activeProfile, accent)
                }
            }

            // Bottom Navigation Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++ else onFinish()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == totalSteps - 1) "Enter Home Screen" else "Continue",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        if (step == totalSteps - 1) Icons.Default.RocketLaunch else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepWelcome(accent: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.nova_app_icon_clean),
            contentDescription = "Nova Launcher emblem",
            modifier = Modifier
                .size(110.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(30.dp))
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Welcome to Nova",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "One native Android launcher. Eleven complete OS-inspired home screen worlds with instant Theme DNA switching.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun StepExplainDefaultLauncher(accent: Color) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
    ) {
        Icon(Icons.Default.Layers, contentDescription = null, tint = accent, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(18.dp))
        Text("Genuine Native Android Home", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Nova replaces your stock home screen directly — never running as a slow overlay on top of another launcher.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("• Pressing Home opens Nova immediately", style = MaterialTheme.typography.bodyMedium)
                Text("• Hosts real Android AppWidgets & App Shortcuts", style = MaterialTheme.typography.bodyMedium)
                Text("• Works 100% offline with zero unnecessary permissions", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun StepSetDefaultHome(
    isDefaultHome: Boolean,
    accent: Color,
    onRequestDefaultHome: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(
            if (isDefaultHome) Icons.Default.CheckCircle else Icons.Default.Home,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = if (isDefaultHome) "Nova is Your Default Home!" else "Select Nova as Default Home",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (isDefaultHome) {
                "You're all set. Pressing Android's Home button now launches Nova directly."
            } else {
                "Tap the button below and select Nova Launcher in Android's Default Home app dialog. You can switch back anytime."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        if (!isDefaultHome) {
            Button(
                onClick = onRequestDefaultHome,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.height(52.dp).testTag("onboarding_set_default_home")
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Choose Default Home App", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StepSelectExperience(
    activeExperienceId: String,
    accent: Color,
    onSelectExperience: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Pick Your First Experience", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "You can switch between all 11 experiences anytime with zero data loss.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ExperienceId.entries) { exp ->
                val selected = activeExperienceId == exp.name
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectExperience(exp.name) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(exp.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepChooseWallpaper(
    profile: ThemeDnaProfile,
    accent: Color,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit
) {
    val options = listOf(
        WallpaperType.BUNDLED_NOTHING,
        WallpaperType.BUNDLED_ONEUI,
        WallpaperType.BUNDLED_PIXEL,
        WallpaperType.PROCEDURAL_IOS_GLASS,
        WallpaperType.PROCEDURAL_CYBER_GRID,
        WallpaperType.PROCEDURAL_AMOLED_PURE,
        WallpaperType.SYSTEM_LIVE
    )
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Choose a Wallpaper", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Each Experience stores its own independent wallpaper.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
        ) {
            NovaWallpaperBackground(profile = profile)
        }
        Spacer(Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { wall ->
                FilterChip(
                    selected = profile.wallpaperType == wall.name,
                    onClick = { onUpdateProfile { it.copy(wallpaperType = wall.name) } },
                    label = { Text(wall.label) }
                )
            }
        }
    }
}

@Composable
private fun StepCustomizeIcons(
    profile: ThemeDnaProfile,
    accent: Color,
    onUpdateProfile: ((ThemeDnaProfile) -> ThemeDnaProfile) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        Text("Style Your Icons", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Pick a silhouette and label style. You can also import PNG/JPG icons inside Icon Studio.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 22.dp)
        ) {
            listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(shapeForIcon(profile.iconShape))
                            .background(if (idx == 0) accent else accent.copy(alpha = 0.25f))
                    ) {
                        Text(letter, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                    }
                    if (profile.showIconLabels) {
                        Spacer(Modifier.height(6.dp))
                        Text("App ${idx + 1}", fontSize = 11.sp)
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(IconShape.entries) { shape ->
                FilterChip(
                    selected = profile.iconShape == shape.name,
                    onClick = { onUpdateProfile { it.copy(iconShape = shape.name) } },
                    label = { Text(shape.label) }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show App Labels")
            Switch(
                checked = profile.showIconLabels,
                onCheckedChange = { c -> onUpdateProfile { it.copy(showIconLabels = c) } }
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Monochrome Adaptive Look")
            Switch(
                checked = profile.monochromeIcons,
                onCheckedChange = { c -> onUpdateProfile { it.copy(monochromeIcons = c) } }
            )
        }
    }
}

@Composable
private fun StepIntroduceWidgets(profile: ThemeDnaProfile) {
    val expEnum = runCatching { ExperienceId.valueOf(profile.experienceId) }.getOrDefault(ExperienceId.NOTHING_OS)
    val sampleWidgets = remember(expEnum) { DefaultWidgetFactory.builtInWidgetsFor(expEnum) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
        Text("Signature & Native Widgets", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Build custom clocks, battery, calendar, photo, notes, and gaming telemetry widgets in Widget Studio — or add any native Android AppWidget.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        sampleWidgets.forEach { w ->
            NovaCustomWidgetCard(widget = w)
        }
    }
}

@Composable
private fun StepReadyToEnter(profile: ThemeDnaProfile, accent: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = accent, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(18.dp))
        Text("Your ${profile.displayName} World Is Ready", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Swipe up for your App Drawer, double-tap empty space to switch OS Experiences, or long-press the wallpaper to open Nova Home Editor.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
