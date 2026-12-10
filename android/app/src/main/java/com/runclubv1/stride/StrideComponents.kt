package com.runclubv1.stride

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class StridePalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val primary: Color,
    val mint: Color,
    val pale: Color,
    val border: Color,
    val error: Color,
    val warm: Color,
    val water: Color,
    val waterHighlight: Color,
    val star: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroText: Color,
    val heroCaption: Color,
)

internal val DayStridePalette = StridePalette(
    isDark = false,
    background = Color(0xFFEDF6FB),
    surface = Color(0xFFFFFFFF),
    ink = Color(0xFF17243A),
    muted = Color(0xFF71889A),
    primary = Color(0xFF147FA9),
    mint = Color(0xFF65AEC2),
    pale = Color(0xFFDFF2FA),
    border = Color(0xFFDDEAF1),
    error = Color(0xFFB63F43),
    warm = Color(0xFFFFF1CE),
    water = Color(0xFF55B7D0),
    waterHighlight = Color(0xFFB2E5EF),
    star = Color(0xFFFFFFFF),
    heroStart = Color(0xFF9ED6E8),
    heroEnd = Color(0xFFE9F3D2),
    heroText = Color(0xFF416F81),
    heroCaption = Color(0xFF628B9A),
)

internal val NightStridePalette = StridePalette(
    isDark = true,
    background = Color(0xFF091326),
    surface = Color(0xFF14213A),
    ink = Color(0xFFE8F1FA),
    muted = Color(0xFFA0B1C6),
    primary = Color(0xFF7CD6F1),
    mint = Color(0xFF75C8D4),
    pale = Color(0xFF233952),
    border = Color(0xFF34445D),
    error = Color(0xFFFF9297),
    warm = Color(0xFF493A2A),
    water = Color(0xFF55B7D0),
    waterHighlight = Color(0xFFB2E5EF),
    star = Color(0xFFE6F4FF),
    heroStart = Color(0xFF213451),
    heroEnd = Color(0xFF17253B),
    heroText = Color(0xFFD9EDF8),
    heroCaption = Color(0xFFA0B9CA),
)

internal val LocalStridePalette = staticCompositionLocalOf { DayStridePalette }

val Sky: Color
    @Composable get() = LocalStridePalette.current.background
val White: Color
    @Composable get() = LocalStridePalette.current.surface.copy(alpha = 0.94f)
val Ink: Color
    @Composable get() = LocalStridePalette.current.ink
val Muted: Color
    @Composable get() = LocalStridePalette.current.muted
val StrideBlue: Color
    @Composable get() = LocalStridePalette.current.primary
val StrideMint: Color
    @Composable get() = LocalStridePalette.current.mint
val PaleBlue: Color
    @Composable get() = LocalStridePalette.current.pale
val Border: Color
    @Composable get() = LocalStridePalette.current.border
val ErrorRed: Color
    @Composable get() = LocalStridePalette.current.error
val Warm: Color
    @Composable get() = LocalStridePalette.current.warm

@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
fun ScreenHeader(eyebrow: String, title: String, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = eyebrow.uppercase(),
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
            )
            Text(text = title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        trailing?.invoke()
    }
}

@Composable
fun StrideCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        subtitle?.let { Text(it, color = Muted, fontSize = 13.sp) }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(containerColor = StrideBlue),
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun QuietButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(text)
    }
}

@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PaleBlue,
            selectedLabelColor = StrideBlue,
        ),
    )
}

@Composable
fun EventPhotoPlaceholder(title: String, inaugural: Boolean = false) {
    val palette = LocalStridePalette.current
    val colors = if (inaugural) {
        listOf(palette.heroStart, palette.heroEnd)
    } else {
        listOf(palette.heroStart.copy(alpha = 0.82f), palette.heroEnd)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(158.dp)
            .background(Brush.linearGradient(colors), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = palette.heroText, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("PHOTO PLACEHOLDER", color = palette.heroCaption, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
fun MetaPill(text: String, background: Color? = null, foreground: Color? = null) {
    val palette = LocalStridePalette.current
    Text(
        text = text,
        modifier = Modifier
            .background(background ?: palette.pale, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = foreground ?: palette.primary,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.3.sp,
    )
}

@Composable
fun SpacerHeight(height: Int) {
    Spacer(modifier = Modifier.height(height.dp))
}

fun openExternalUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app can open this link.", Toast.LENGTH_SHORT).show()
    }
}

fun launchRunApp(context: Context, packageId: String, playStoreUrl: String) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageId)
    if (launchIntent == null) {
        openExternalUrl(context, playStoreUrl)
        return
    }

    try {
        context.startActivity(launchIntent)
    } catch (_: ActivityNotFoundException) {
        openExternalUrl(context, playStoreUrl)
    }
}
