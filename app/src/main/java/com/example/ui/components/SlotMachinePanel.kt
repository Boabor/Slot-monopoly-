package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalizedStrings
import com.example.model.SlotResult
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGlow
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonCabinet
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.InkDark
import com.example.ui.theme.IvoryTile
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextOnDark
import kotlinx.coroutines.delay

@Composable
fun SlotMachinePanel(
    slotResult: SlotResult,
    spinGeneration: Int,
    isSpinning: Boolean,
    canSpin: Boolean,
    isExtraTurn: Boolean,
    strings: LocalizedStrings,
    onSpinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animated chasing neon marquee bulbs along top rim
    var bulbPhase by remember { mutableIntStateOf(0) }
    LaunchedEffect(isSpinning) {
        while (true) {
            bulbPhase = (bulbPhase + 1) % 8
            delay(if (isSpinning) 95L else 360L)
        }
    }

    val leverProgress = remember { Animatable(0f) }
    LaunchedEffect(spinGeneration) {
        if (spinGeneration > 0) {
            leverProgress.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
            leverProgress.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    val cabinetBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B1354), Color(0xFF1A0D3B), Color(0xFF100728))
    )
    val neonRimBrush = Brush.linearGradient(
        colors = listOf(BrassBright, NeonMagenta, NeonCyan, BrassGold)
    )
    val reelBezelBrush = Brush.linearGradient(
        colors = listOf(BrassDark, BrassBright, NeonCyan.copy(alpha = 0.7f), BrassGold)
    )

    val showTripleGlow = !isSpinning && spinGeneration > 0 && slotResult.isTriple
    val outerBorderColor by animateColorAsState(
        targetValue = when {
            showTripleGlow -> BrassGlow
            isSpinning -> NeonCyan
            else -> BrassGold
        },
        animationSpec = tween(220),
        label = "arcadeCabinetBorder"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Luminous Compact Neon Arcade Slot Cabinet (Reels 0..4, Sum 1..12)
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(15.dp))
                .background(cabinetBrush)
                .border(2.dp, outerBorderColor, RoundedCornerShape(15.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Chasing Arcade Marquee Bulbs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(9) { idx ->
                    val lit = if (showTripleGlow) {
                        (idx + bulbPhase) % 2 == 0
                    } else {
                        idx % 4 == bulbPhase % 4 || (isSpinning && (idx + bulbPhase) % 2 == 0)
                    }
                    val bulbColor = when {
                        showTripleGlow && lit -> BrassGlow
                        lit && idx % 2 == 0 -> BrassBright
                        lit -> NeonCyan
                        else -> Color(0xFF3E2D6B)
                    }
                    Box(
                        modifier = Modifier
                            .size(if (lit) 5.5.dp else 4.dp)
                            .clip(CircleShape)
                            .background(bulbColor)
                    )
                }
            }

            // Header: Arcade Title + Digital LED Sum Readout (1..12)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (showTripleGlow) BrassGlow else NeonCyan,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (showTripleGlow) strings.tripleJackpotBadge else strings.slotTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showTripleGlow) BrassGlow else BrassBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(EmeraldDeep)
                        .border(
                            1.2.dp,
                            if (showTripleGlow) BrassGlow else NeonCyan.copy(alpha = 0.75f),
                            RoundedCornerShape(7.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isSpinning) {
                            "· · ·"
                        } else {
                            "${slotResult.reel1}+${slotResult.reel2}+${slotResult.reel3} = ${slotResult.sum}"
                        },
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = if (showTripleGlow) BrassGlow else NeonCyan
                    )
                }
            }

            // 3-Reel Glossy Arcade Drum Window (0..4)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070A19))
                    .border(2.dp, reelBezelBrush, RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadeReelDrum(
                        targetValue = slotResult.reel1,
                        spinGeneration = spinGeneration,
                        stopDelayMs = 400L,
                        isHighlight = showTripleGlow,
                        modifier = Modifier.weight(1f)
                    )
                    ArcadeReelDrum(
                        targetValue = slotResult.reel2,
                        spinGeneration = spinGeneration,
                        stopDelayMs = 680L,
                        isHighlight = showTripleGlow,
                        modifier = Modifier.weight(1f)
                    )
                    ArcadeReelDrum(
                        targetValue = slotResult.reel3,
                        spinGeneration = spinGeneration,
                        stopDelayMs = 960L,
                        isHighlight = showTripleGlow,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Glowing Cyan & Gold Center Payline Pointers
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(width = 4.dp, height = 14.dp)
                        .background(NeonCyan, RoundedCornerShape(2.dp))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 4.dp, height = 14.dp)
                        .background(NeonCyan, RoundedCornerShape(2.dp))
                )
            }

            // Glossy Arcade Push-Button SPIN
            Button(
                onClick = onSpinClick,
                enabled = canSpin && !isSpinning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .border(
                        width = if (canSpin && !isSpinning) 1.4.dp else 0.dp,
                        brush = neonRimBrush,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .testTag("spin_slot_button"),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isExtraTurn && canSpin) NeonMagenta else BrassGold,
                    contentColor = if (isExtraTurn && canSpin) Color.White else EmeraldDeep,
                    disabledContainerColor = EmeraldFelt.copy(alpha = 0.6f),
                    disabledContentColor = TextOnDark.copy(alpha = 0.42f)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Casino,
                    contentDescription = strings.spinButton,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when {
                        isSpinning -> strings.spinningLabel
                        isExtraTurn && canSpin -> strings.spinAgainButton
                        else -> strings.spinButton
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        // Sleek Chrome & Neon-Ruby Arcade Lever
        ArcadeSlotLever(
            pullProgress = leverProgress.value,
            enabled = canSpin && !isSpinning,
            onPull = onSpinClick
        )
    }
}

@Composable
private fun ArcadeReelDrum(
    targetValue: Int,
    spinGeneration: Int,
    stopDelayMs: Long,
    isHighlight: Boolean,
    modifier: Modifier = Modifier
) {
    var displayedValue by remember { mutableIntStateOf(targetValue.coerceIn(0, 4)) }
    var reelSpinning by remember { mutableStateOf(false) }

    LaunchedEffect(spinGeneration) {
        if (spinGeneration == 0) {
            displayedValue = targetValue.coerceIn(0, 4)
            return@LaunchedEffect
        }
        reelSpinning = true
        val startMs = System.currentTimeMillis()
        var ticker = (targetValue + spinGeneration) % 5
        while (System.currentTimeMillis() - startMs < stopDelayMs) {
            ticker = (ticker + 1) % 5 // cycles cleanly through 0, 1, 2, 3, 4
            displayedValue = ticker
            delay(50L)
        }
        displayedValue = targetValue.coerceIn(0, 4)
        reelSpinning = false
    }

    val bounceScale by animateFloatAsState(
        targetValue = if (reelSpinning) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "arcadeReelBounce"
    )

    val spec = arcadeSymbolSpec(displayedValue)
    val drumBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFC7D0EA),
            IvoryTile,
            Color.White,
            Color.White,
            IvoryTile,
            Color(0xFFC7D0EA)
        )
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .scale(bounceScale)
            .clip(RoundedCornerShape(7.dp))
            .background(drumBrush)
            .border(
                width = if (isHighlight) 1.8.dp else 1.dp,
                color = if (isHighlight) BrassGlow else spec.tint.copy(alpha = 0.55f),
                shape = RoundedCornerShape(7.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(if (reelSpinning) 0.68f else 1f)
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = displayedValue.toString(),
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                lineHeight = 22.sp,
                color = if (displayedValue == 0) Color(0xFF6B7394) else InkDark,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ArcadeSlotLever(
    pullProgress: Float,
    enabled: Boolean,
    onPull: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(26.dp)
            .height(94.dp)
            .clickable(enabled = enabled, onClick = onPull)
            .testTag("slot_lever_handle"),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(width = 8.dp, height = 22.dp)
                .clip(RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
                .background(BrassDark)
                .border(1.dp, BrassBright, RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val pivot = Offset(6.dp.toPx(), size.height * 0.56f)
            val topTipY = size.height * 0.16f
            val bottomTipY = size.height * 0.84f
            val currentTipY = topTipY + (bottomTipY - topTipY) * pullProgress
            val tipX = size.width * 0.66f

            drawLine(
                color = Color(0xFFE5ECFF),
                start = pivot,
                end = Offset(tipX, currentTipY),
                strokeWidth = 4.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = NeonCyan.copy(alpha = 0.7f),
                start = pivot,
                end = Offset(tipX, currentTipY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val knobOffsetY = (-30f + 56f * pullProgress).dp
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-1).dp, y = knobOffsetY)
                .size(17.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (enabled) {
                            listOf(Color.White, NeonMagenta, CrimsonDark)
                        } else {
                            listOf(BrassDark, CrimsonDark)
                        }
                    )
                )
                .border(1.4.dp, BrassBright, CircleShape)
        )
    }
}

private data class ArcadeSymbolVisual(
    val icon: ImageVector,
    val tint: Color
)

private fun arcadeSymbolSpec(value: Int): ArcadeSymbolVisual = when (value) {
    0 -> ArcadeSymbolVisual(Icons.Rounded.RadioButtonUnchecked, Color(0xFF7C85A8))
    1 -> ArcadeSymbolVisual(Icons.Rounded.LocalFlorist, Color(0xFFFF2E63))
    2 -> ArcadeSymbolVisual(Icons.Rounded.Bolt, Color(0xFFFF9100))
    3 -> ArcadeSymbolVisual(Icons.Rounded.Diamond, Color(0xFF00ACC1))
    else -> ArcadeSymbolVisual(Icons.Rounded.WorkspacePremium, Color(0xFFFFB300))
}
