package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.MonopolyUiState
import com.example.model.TokenShape
import com.example.model.playerPalette
import com.example.ui.components.RulesDialog
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGlow
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextSecondaryOnDark

@Composable
fun LobbyScreen(
    state: MonopolyUiState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPlayerCountSelected: (Int) -> Unit,
    onToggleSlotBot: (Int) -> Unit,
    onStartGame: () -> Unit,
    onShowRules: (Boolean) -> Unit
) {
    val strings = AppStrings.forLanguage(state.language)

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-Bleed Vibrant Neon Arcade Tabletop Hero Art
        Image(
            painter = painterResource(id = R.drawable.img_arcade_lobby_1795794140057),
            contentDescription = strings.appTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Rich Cinematic Scrim for Contrast & Depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            EmeraldDeep.copy(alpha = 0.72f),
                            EmeraldDeep.copy(alpha = 0.42f),
                            EmeraldDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Floating Brand Emblem over the Scenic Slot & Houses Tabletop
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmeraldDeep.copy(alpha = 0.74f))
                        .border(1.5.dp, BrassGold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = BrassGlow,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(
                            color = BrassGold.copy(alpha = 0.55f),
                            thickness = 1.dp,
                            modifier = Modifier.width(88.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextOnDark.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassBright.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // RIGHT: Sleek Glassmorphic Art Deco Setup Card
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EmeraldDeep.copy(alpha = 0.86f))
                    .border(1.8.dp, BrassGold, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Language Pills + Rules Icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == state.language
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) BrassGold else EmeraldCard.copy(alpha = 0.85f))
                                    .border(
                                        1.dp,
                                        if (selected) BrassBright else EmeraldBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onLanguageSelected(lang) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("lang_${lang.code.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) EmeraldDeep else TextOnDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { onShowRules(true) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(EmeraldCard.copy(alpha = 0.9f))
                            .border(1.dp, BrassDark, CircleShape)
                            .testTag("lobby_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = strings.rulesButton,
                            tint = BrassBright
                        )
                    }
                }

                // Player Count & Simple Human/Bot Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.playersLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGlow
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(2, 3, 4).forEach { count ->
                                val active = state.lobbyPlayerCount == count
                                Box(
                                    modifier = Modifier
                                        .size(width = 48.dp, height = 36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) BrassGold else EmeraldCard)
                                        .border(
                                            1.dp,
                                            if (active) BrassBright else EmeraldBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onPlayerCountSelected(count) }
                                        .testTag("player_count_$count"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (active) EmeraldDeep else TextOnDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    val activeSlots = state.lobbySlots.take(state.lobbyPlayerCount)
                    val shapes = TokenShape.entries
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeSlots.chunked(2).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSlots.forEach { slot ->
                                    val color = playerPalette[slot.index % playerPalette.size]
                                    val glyph = shapes[slot.index % shapes.size].glyph
                                    val label = if (slot.isBot) {
                                        strings.botDefaultName(slot.index + 1)
                                    } else {
                                        strings.playerDefaultName(slot.index + 1)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(EmeraldCard.copy(alpha = 0.92f))
                                            .border(1.2.dp, color.copy(alpha = 0.8f), RoundedCornerShape(11.dp))
                                            .clickable { onToggleSlotBot(slot.index) }
                                            .padding(horizontal = 9.dp)
                                            .testTag("lobby_slot_${slot.index}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(21.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                                    .border(1.2.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = glyph,
                                                    fontSize = 10.5.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextOnDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(EmeraldDeep)
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (slot.isBot) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = if (slot.isBot) TextSecondaryOnDark else BrassBright,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (slot.isBot) strings.bot else strings.human,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (slot.isBot) TextSecondaryOnDark else BrassBright
                                            )
                                        }
                                    }
                                }
                                if (rowSlots.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Golden PLAY Button
                Button(
                    onClick = onStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = EmeraldDeep
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.playButton,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }

    if (state.showRulesDialog) {
        RulesDialog(
            state = state,
            onDismiss = { onShowRules(false) }
        )
    }
}
