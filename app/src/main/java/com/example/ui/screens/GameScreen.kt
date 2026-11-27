package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.BoardLocalization
import com.example.model.BoardTile
import com.example.model.MonopolyUiState
import com.example.model.Player
import com.example.model.TurnPhase
import com.example.ui.components.MonopolyBoard
import com.example.ui.components.PropertyManagerDialog
import com.example.ui.components.RulesDialog
import com.example.ui.components.SlotMachinePanel
import com.example.ui.components.TileDeedDialog
import com.example.ui.components.VictoryDialog
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGlow
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GroupOrange
import com.example.ui.theme.HouseGreen
import com.example.ui.theme.InkDark
import com.example.ui.theme.IvoryTile
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextSecondaryOnDark
import com.example.viewmodel.MonopolyViewModel

@Composable
fun GameScreen(
    state: MonopolyUiState,
    viewModel: MonopolyViewModel
) {
    val strings = AppStrings.forLanguage(state.language)
    val currentPlayer = state.currentPlayer
    val isHumanTurn = currentPlayer != null && !currentPlayer.isBot && !currentPlayer.isBankrupt
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        when {
            state.selectedTileIndex != null -> viewModel.selectTile(null)
            state.showPropertyManager -> viewModel.setShowPropertyManager(false)
            state.showRulesDialog -> viewModel.setShowRulesDialog(false)
            else -> showExitConfirm = true
        }
    }

    // Full-screen Monopoly Board fills the entire landscape display with zero wasted empty margins!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        MonopolyBoard(
            state = state,
            onTileClick = { viewModel.selectTile(it) },
            modifier = Modifier.fillMaxSize()
        ) {
            // Spacious Ornate Board Center: Player Strip + Compact Slot Machine + Live Turn Console
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // TOP STRIP: Players Scoreboard + Compact Utility Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        state.players.forEachIndexed { idx, player ->
                            PlayerCompactChip(
                                player = player,
                                isActive = idx == state.currentPlayerIndex,
                                propertyCount = state.ownership.values.count { it.ownerId == player.id },
                                language = state.language,
                                strings = strings,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Compact Toolbar Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val ownedCount = currentPlayer?.let { p ->
                            state.ownership.values.count { it.ownerId == p.id }
                        } ?: 0

                        // Assets / Build Pill
                        Row(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isHumanTurn) EmeraldCard.copy(alpha = 0.94f)
                                    else EmeraldDeep.copy(alpha = 0.65f)
                                )
                                .border(
                                    1.dp,
                                    if (isHumanTurn) BrassGold else EmeraldBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(enabled = isHumanTurn) {
                                    viewModel.setShowPropertyManager(true)
                                }
                                .padding(horizontal = 8.dp)
                                .testTag("open_properties_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HomeWork,
                                contentDescription = strings.propertiesButton,
                                tint = BrassBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "$ownedCount",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrassGlow,
                                fontSize = 11.sp
                            )
                        }

                        // Language Switch Pill
                        Row(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldDeep.copy(alpha = 0.85f))
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    val all = AppLanguage.entries
                                    val next = all[(all.indexOf(state.language) + 1) % all.size]
                                    viewModel.setLanguage(next)
                                }
                                .padding(horizontal = 7.dp)
                                .testTag("ingame_lang_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = BrassBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = state.language.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOnDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }

                        // Rules Button
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldDeep.copy(alpha = 0.85f))
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.setShowRulesDialog(true) }
                                .testTag("ingame_rules_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = strings.rulesButton,
                                tint = BrassBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Menu Button
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldDeep.copy(alpha = 0.85f))
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(8.dp))
                                .clickable { showExitConfirm = true }
                                .testTag("ingame_menu_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = strings.menuButton,
                                tint = TextOnDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // MAIN CENTER STAGE: Compact Slot Machine (Left) + Live Street & Actions (Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canHumanSpin = isHumanTurn && (
                        state.turnPhase == TurnPhase.WAITING_TO_SPIN ||
                            (state.turnPhase == TurnPhase.TURN_COMPLETE && state.hasExtraTurn)
                        )

                    // Compact Jewel-Like Slot Machine (~44% of center area)
                    SlotMachinePanel(
                        slotResult = state.slotResult,
                        spinGeneration = state.spinGeneration,
                        isSpinning = state.isSlotSpinning,
                        canSpin = canHumanSpin,
                        isExtraTurn = state.hasExtraTurn,
                        strings = strings,
                        onSpinClick = { viewModel.spinSlot() },
                        modifier = Modifier.weight(0.92f)
                    )

                    // Right Center Console: Live Current Tile Preview + Turn Status + Simple Buttons
                    val activeTile = currentPlayer?.let { state.tiles.getOrNull(it.position) }
                    CenterTurnConsole(
                        state = state,
                        activeTile = activeTile,
                        isHumanTurn = isHumanTurn,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1.08f)
                            .fillMaxHeight()
                    )
                }
            }

            // Floating Chance / Community Chest Card Reveal over the Center Felt
            AnimatedVisibility(
                visible = state.activeCard != null,
                enter = fadeIn() + scaleIn(initialScale = 0.88f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f),
                modifier = Modifier.align(Alignment.Center)
            ) {
                state.activeCard?.let { card ->
                    val accent = if (card.isChance) GroupOrange else Color(0xFF42A5F5)
                    val title = if (card.isChance) strings.chanceTitle else strings.chestTitle
                    val desc = BoardLocalization.cardDescription(card.id, state.language)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IvoryTile)
                            .border(2.5.dp, accent, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (card.isChance) Icons.Rounded.HelpOutline else Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkDark,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isHumanTurn) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.acknowledgeCard() },
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("card_acknowledge_button"),
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = strings.continueButton,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Tile Deed Inspector
    state.selectedTileIndex?.let { idx ->
        state.tiles.getOrNull(idx)?.let { tile ->
            TileDeedDialog(
                tile = tile,
                state = state,
                viewModel = viewModel,
                onDismiss = { viewModel.selectTile(null) }
            )
        }
    }

    // Property Manager Modal
    if (state.showPropertyManager) {
        PropertyManagerDialog(
            state = state,
            viewModel = viewModel,
            onDismiss = { viewModel.setShowPropertyManager(false) }
        )
    }

    // Rules Modal
    if (state.showRulesDialog) {
        RulesDialog(
            state = state,
            onDismiss = { viewModel.setShowRulesDialog(false) }
        )
    }

    // Victory Modal
    if (state.turnPhase == TurnPhase.GAME_OVER && state.winner != null) {
        VictoryDialog(
            winner = state.winner,
            state = state,
            onPlayAgain = { viewModel.startGame() },
            onReturnToMenu = { viewModel.returnToLobby() }
        )
    }

    // Exit Confirmation Dialog
    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = EmeraldFelt,
            titleContentColor = BrassGlow,
            textContentColor = TextOnDark,
            title = { Text(strings.newGameConfirmTitle) },
            text = { Text(strings.newGameConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        viewModel.returnToLobby()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                ) {
                    Text(strings.confirmYes, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(strings.confirmCancel, color = TextSecondaryOnDark)
                }
            }
        )
    }
}

@Composable
private fun PlayerCompactChip(
    player: Player,
    isActive: Boolean,
    propertyCount: Int,
    language: AppLanguage,
    strings: com.example.localization.LocalizedStrings,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        player.isBankrupt -> EmeraldBorder.copy(alpha = 0.35f)
        isActive -> BrassBright
        else -> EmeraldBorder.copy(alpha = 0.8f)
    }

    Row(
        modifier = modifier
            .height(36.dp)
            .alpha(if (player.isBankrupt) 0.45f else 1f)
            .clip(RoundedCornerShape(9.dp))
            .background(
                if (isActive) EmeraldCard.copy(alpha = 0.95f)
                else EmeraldDeep.copy(alpha = 0.82f)
            )
            .border(if (isActive) 1.6.dp else 1.dp, borderColor, RoundedCornerShape(9.dp))
            .padding(horizontal = 6.dp)
            .testTag("player_card_${player.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(player.color)
                .border(1.2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = player.tokenShape.glyph,
                fontSize = 9.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) BrassGlow else TextOnDark,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!player.isBankrupt) {
                    Text(
                        text = if (player.inJail) strings.inJailTag else "▪$propertyCount",
                        fontFamily = MonoFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (player.inJail) GroupOrange else TextSecondaryOnDark
                    )
                }
            }
            Text(
                text = if (player.isBankrupt) strings.bankruptTag else AppStrings.formatMoney(player.money, language),
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                color = when {
                    player.isBankrupt || player.money < 0 -> CrimsonBright
                    else -> TextOnDark
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CenterTurnConsole(
    state: MonopolyUiState,
    activeTile: BoardTile?,
    isHumanTurn: Boolean,
    viewModel: MonopolyViewModel,
    modifier: Modifier = Modifier
) {
    val strings = AppStrings.forLanguage(state.language)
    val player = state.currentPlayer

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(EmeraldDeep.copy(alpha = 0.84f))
            .border(1.2.dp, BrassDark, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Current Tile Mini Preview Header
        if (activeTile != null) {
            val tileName = BoardLocalization.tileName(activeTile.index, state.language)
            val ownership = state.ownership[activeTile.index]
            val owner = ownership?.let { o -> state.players.firstOrNull { it.id == o.ownerId } }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(EmeraldSurface.copy(alpha = 0.9f))
                    .border(1.dp, EmeraldBorder, RoundedCornerShape(8.dp))
                    .clickable { viewModel.selectTile(activeTile.index) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 8.dp, height = 22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(activeTile.colorGroup?.color ?: BrassGold)
                    )
                    Column {
                        Text(
                            text = tileName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextOnDark,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = when {
                            !activeTile.isPurchasable && activeTile.taxAmount > 0 ->
                                "${strings.priceLabel}: ${AppStrings.formatMoney(activeTile.taxAmount, state.language)}"
                            !activeTile.isPurchasable -> strings.appTitle
                            owner != null -> "${strings.ownerLabel}: ${owner.name}"
                            else -> "${strings.unownedLabel} · ${AppStrings.formatMoney(activeTile.price, state.language)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryOnDark,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Concise Live Status Text
        Text(
            text = AppStrings.formatEvent(state.eventBanner, state.language),
            style = MaterialTheme.typography.bodyMedium,
            color = BrassGlow,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("event_status_text")
        )

        // One-Tap Contextual Action Buttons
        if (isHumanTurn && player != null) {
            when (state.turnPhase) {
                TurnPhase.WAITING_TO_SPIN -> {
                    if (player.inJail) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (player.money >= 50) {
                                Button(
                                    onClick = { viewModel.payJailBail() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .testTag("pay_bail_button"),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GroupOrange, contentColor = Color.White)
                                ) {
                                    Text(
                                        text = "${strings.payBailButton} (${AppStrings.formatMoney(50, state.language)})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (player.getOutOfJailCards > 0) {
                                Button(
                                    onClick = { viewModel.useJailCard() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .testTag("use_jail_card_button"),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = strings.useJailCardButton,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        // Quick Assets shortcut while ready to spin
                        OutlinedButton(
                            onClick = { viewModel.setShowPropertyManager(true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = BrassBright, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = strings.propertiesButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextOnDark,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                TurnPhase.AWAITING_BUY_DECISION -> {
                    val tile = activeTile ?: return
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.buyCurrentProperty() },
                            modifier = Modifier
                                .weight(1.35f)
                                .height(40.dp)
                                .testTag("buy_property_button"),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HouseGreen, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${strings.buyButton} ${AppStrings.formatMoney(tile.price, state.language)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.skipCurrentProperty() },
                            modifier = Modifier
                                .weight(0.75f)
                                .height(40.dp)
                                .testTag("skip_property_button"),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = strings.skipButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextOnDark,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                TurnPhase.TURN_COMPLETE -> {
                    if (!state.hasExtraTurn) {
                        Button(
                            onClick = { viewModel.endTurn() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("end_turn_button"),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = EmeraldDeep
                            )
                        ) {
                            Text(
                                text = strings.endTurnButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                TurnPhase.BANKRUPTCY_RISK -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setShowPropertyManager(true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("debt_manage_assets_button"),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                        ) {
                            Text(strings.propertiesButton, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.declareBankruptcy() },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("declare_bankruptcy_button"),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonBright, contentColor = Color.White)
                        ) {
                            Text(strings.bankruptButton, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
