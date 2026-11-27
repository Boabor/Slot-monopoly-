package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppStrings
import com.example.localization.BoardLocalization
import com.example.model.BoardTile
import com.example.model.MonopolyUiState
import com.example.model.Player
import com.example.model.TileType
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGlow
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.HotelRed
import com.example.ui.theme.HouseGreen
import com.example.ui.theme.InkDark
import com.example.ui.theme.IvoryTile
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextSecondaryOnDark
import com.example.viewmodel.MonopolyViewModel

@Composable
fun TileDeedDialog(
    tile: BoardTile,
    state: MonopolyUiState,
    viewModel: MonopolyViewModel,
    onDismiss: () -> Unit
) {
    val strings = AppStrings.forLanguage(state.language)
    val tileName = BoardLocalization.tileName(tile.index, state.language)
    val ownership = state.ownership[tile.index]
    val owner = ownership?.let { entry -> state.players.firstOrNull { it.id == entry.ownerId } }
    val currentPlayer = state.currentPlayer
    val isCurrentOwner = currentPlayer != null && !currentPlayer.isBot && ownership?.ownerId == currentPlayer.id

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = IvoryTile,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .border(2.dp, BrassGold, RoundedCornerShape(16.dp))
                .testTag("tile_deed_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header Color Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(tile.colorGroup?.color ?: EmeraldFelt)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tileName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeButton,
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (tile.isPurchasable) {
                    DeedRow(strings.ownerLabel, owner?.name ?: strings.unownedLabel)
                    DeedRow(strings.priceLabel, AppStrings.formatMoney(tile.price, state.language))

                    when (tile.type) {
                        TileType.PROPERTY -> {
                            DeedRow(strings.baseRentLabel, AppStrings.formatMoney(tile.baseRent, state.language))
                            DeedRow(strings.monopolyRentLabel, AppStrings.formatMoney(tile.baseRent * 2, state.language))
                            DeedRow(strings.houseCostLabel, AppStrings.formatMoney(tile.houseCost, state.language))
                            if (tile.houseRents.size >= 5) {
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(color = InkDark.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("1–4 ${strings.housesLabel}", style = MaterialTheme.typography.bodySmall, color = InkDark)
                                    Text(
                                        tile.houseRents.take(4).joinToString(" / ") { "${state.language.currency}$it" },
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark
                                    )
                                }
                                DeedRow(strings.hotelLabel, AppStrings.formatMoney(tile.houseRents[4], state.language))
                            }
                        }

                        TileType.RAILROAD -> {
                            DeedRow(strings.baseRentLabel, strings.railroadRentHint)
                        }

                        TileType.UTILITY -> {
                            DeedRow(strings.baseRentLabel, strings.utilityRentHint)
                        }

                        else -> Unit
                    }
                    DeedRow(strings.mortgageValueLabel, AppStrings.formatMoney(tile.mortgageValue, state.language))
                } else if (tile.taxAmount > 0) {
                    DeedRow(strings.priceLabel, AppStrings.formatMoney(tile.taxAmount, state.language))
                }

                // Quick Owner Actions directly from Tile Inspector
                if (isCurrentOwner && currentPlayer != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (viewModel.canBuildHouse(currentPlayer.id, tile.index)) {
                            val isHotel = (ownership?.houses ?: 0) == 4
                            Button(
                                onClick = { viewModel.buildHouse(tile.index) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = HouseGreen)
                            ) {
                                Text(
                                    text = "${if (isHotel) strings.buildHotel else strings.buildHouse} (${AppStrings.formatMoney(tile.houseCost, state.language)})",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                        if (viewModel.canMortgage(currentPlayer.id, tile.index)) {
                            OutlinedButton(
                                onClick = { viewModel.mortgageProperty(tile.index) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${strings.mortgage} +${AppStrings.formatMoney(tile.mortgageValue, state.language)}",
                                    fontSize = 11.sp,
                                    color = InkDark,
                                    maxLines = 1
                                )
                            }
                        } else if (viewModel.canUnmortgage(currentPlayer.id, tile.index)) {
                            Button(
                                onClick = { viewModel.unmortgageProperty(tile.index) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                            ) {
                                Text(
                                    text = "${strings.unmortgage} (${AppStrings.formatMoney(viewModel.unmortgageCost(tile), state.language)})",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeedRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkDark.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark
        )
    }
}

@Composable
fun PropertyManagerDialog(
    state: MonopolyUiState,
    viewModel: MonopolyViewModel,
    onDismiss: () -> Unit
) {
    val strings = AppStrings.forLanguage(state.language)
    val player = state.currentPlayer ?: return
    val ownedTiles = state.tiles.filter { state.ownership[it.index]?.ownerId == player.id }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldFelt,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 360.dp)
                .border(2.dp, BrassGold, RoundedCornerShape(16.dp))
                .testTag("property_manager_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HomeWork,
                            contentDescription = null,
                            tint = BrassBright
                        )
                        Text(
                            text = "${strings.propertiesDialogTitle} · ${AppStrings.formatMoney(player.money, state.language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGlow
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeButton,
                            tint = TextOnDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (ownedTiles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noPropertiesHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondaryOnDark,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 4.dp)
                    ) {
                        items(ownedTiles, key = { it.index }) { tile ->
                            val prop = state.ownership[tile.index] ?: return@items
                            val canBuild = viewModel.canBuildHouse(player.id, tile.index)
                            val canSell = viewModel.canSellHouse(player.id, tile.index)
                            val canMort = viewModel.canMortgage(player.id, tile.index)
                            val canUnmort = viewModel.canUnmortgage(player.id, tile.index)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EmeraldCard)
                                    .border(1.dp, EmeraldBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(tile.colorGroup?.color ?: BrassGold)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = BoardLocalization.tileName(tile.index, state.language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextOnDark
                                        )
                                        val statusText = when {
                                            prop.isMortgaged -> strings.mortgagedTag
                                            prop.houses == 5 -> strings.hotelLabel
                                            prop.houses > 0 -> "${strings.housesLabel}: ${prop.houses}"
                                            else -> "${strings.baseRentLabel}: ${AppStrings.formatMoney(tile.baseRent, state.language)}"
                                        }
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (prop.isMortgaged) CrimsonBright else TextSecondaryOnDark
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (canBuild) {
                                        Button(
                                            onClick = { viewModel.buildHouse(tile.index) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = HouseGreen)
                                        ) {
                                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = AppStrings.formatMoney(tile.houseCost, state.language),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    if (canSell) {
                                        OutlinedButton(
                                            onClick = { viewModel.sellHouse(tile.index) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text(
                                                text = "-1 (+${AppStrings.formatMoney(tile.houseCost / 2, state.language)})",
                                                fontSize = 10.sp,
                                                color = BrassBright
                                            )
                                        }
                                    }
                                    if (canMort) {
                                        OutlinedButton(
                                            onClick = { viewModel.mortgageProperty(tile.index) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text(
                                                text = "${strings.mortgage} +${tile.mortgageValue}",
                                                fontSize = 10.sp,
                                                color = TextOnDark
                                            )
                                        }
                                    } else if (canUnmort) {
                                        Button(
                                            onClick = { viewModel.unmortgageProperty(tile.index) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                                        ) {
                                            Text(
                                                text = "${strings.unmortgage} ${viewModel.unmortgageCost(tile)}",
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RulesDialog(
    state: MonopolyUiState,
    onDismiss: () -> Unit
) {
    val strings = AppStrings.forLanguage(state.language)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldFelt,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .border(2.dp, BrassGold, RoundedCornerShape(16.dp))
                .testTag("rules_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.rulesTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrassGlow
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeButton,
                            tint = TextOnDark
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                strings.rulesBullets.forEachIndexed { idx, line ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = BrassBright,
                            fontSize = 13.sp
                        )
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextOnDark
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep)
                ) {
                    Text(strings.continueButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VictoryDialog(
    winner: Player,
    state: MonopolyUiState,
    onPlayAgain: () -> Unit,
    onReturnToMenu: () -> Unit
) {
    val strings = AppStrings.forLanguage(state.language)

    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmeraldFelt,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .border(2.5.dp, BrassBright, RoundedCornerShape(18.dp))
                .testTag("victory_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = BrassGlow,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.victoryTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrassGlow
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.victorySubtitle(winner.name),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOnDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AppStrings.formatMoney(winner.money, state.language),
                    fontFamily = MonoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrassBright
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onReturnToMenu,
                        modifier = Modifier.testTag("victory_menu_button")
                    ) {
                        Text(strings.menuButton, color = TextOnDark)
                    }
                    Button(
                        onClick = onPlayAgain,
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EmeraldDeep),
                        modifier = Modifier.testTag("victory_play_again_button")
                    ) {
                        Text(strings.playAgainButton, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
