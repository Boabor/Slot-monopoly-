package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsSubway
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.BoardLocalization
import com.example.model.BoardTile
import com.example.model.MonopolyUiState
import com.example.model.Player
import com.example.model.PropertyOwnership
import com.example.model.TileType
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGlow
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonCabinet
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.GroupOrange
import com.example.ui.theme.HotelRed
import com.example.ui.theme.HouseGreen
import com.example.ui.theme.InkDark
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MortgageOverlay
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

private enum class BoardEdge { TOP, BOTTOM, LEFT, RIGHT, CORNER }

/**
 * Full-bleed luminous widescreen arcade Monopoly board filling the entire horizontal screen.
 * Glowing neon-gold & cyan chrome framing, glossy street tiles, owner color ribbons, and a
 * spacious midnight-arcade tabletop center hosting the compact Slot Machine and live HUD.
 */
@Composable
fun MonopolyBoard(
    state: MonopolyUiState,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val activePlayerPos = state.currentPlayer?.position

    val outerArcadeFrameBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1A2254), Color(0xFF0C102B), Color(0xFF24144D))
    )
    val neonOuterRim = Brush.linearGradient(
        colors = listOf(BrassGold, NeonCyan, BrassBright, NeonMagenta, BrassGold)
    )
    val neonCenterRim = Brush.linearGradient(
        colors = listOf(NeonCyan, BrassGold, NeonMagenta, BrassBright)
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(outerArcadeFrameBrush)
            .border(2.2.dp, neonOuterRim, RoundedCornerShape(14.dp))
            .padding(3.dp)
            .testTag("monopoly_board")
    ) {
        val sideColWidth = (maxWidth * 0.145f).coerceIn(92.dp, 152.dp)
        val topBottomHeight = (maxHeight * 0.165f).coerceIn(50.dp, 84.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(9.dp))
                .background(IvoryBoard)
                .border(1.dp, Color(0xFF425299), RoundedCornerShape(9.dp))
        ) {
            // TOP ROW: 20 (Free Parking), 21..29, 30 (Go To Jail)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topBottomHeight)
            ) {
                BoardTileCell(
                    tile = state.tiles[20],
                    edge = BoardEdge.CORNER,
                    state = state,
                    isHighlighted = activePlayerPos == 20,
                    onClick = { onTileClick(20) },
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                )
                for (idx in 21..29) {
                    BoardTileCell(
                        tile = state.tiles[idx],
                        edge = BoardEdge.TOP,
                        state = state,
                        isHighlighted = activePlayerPos == idx,
                        onClick = { onTileClick(idx) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                BoardTileCell(
                    tile = state.tiles[30],
                    edge = BoardEdge.CORNER,
                    state = state,
                    isHighlighted = activePlayerPos == 30,
                    onClick = { onTileClick(30) },
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                )
            }

            // MIDDLE BAND: Left Column (19..11) + Luminous Arcade Tabletop Center + Right Column (31..39)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                ) {
                    for (idx in 19 downTo 11) {
                        BoardTileCell(
                            tile = state.tiles[idx],
                            edge = BoardEdge.LEFT,
                            state = state,
                            isHighlighted = activePlayerPos == idx,
                            onClick = { onTileClick(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                // LUMINOUS ARCADE CENTER TABLETOP
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(EmeraldFelt)
                        .border(1.8.dp, neonCenterRim, RoundedCornerShape(2.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arcade_center_1795794146645),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        EmeraldDeep.copy(alpha = 0.35f),
                                        EmeraldDeep.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )
                    centerContent()
                }

                Column(
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                ) {
                    for (idx in 31..39) {
                        BoardTileCell(
                            tile = state.tiles[idx],
                            edge = BoardEdge.RIGHT,
                            state = state,
                            isHighlighted = activePlayerPos == idx,
                            onClick = { onTileClick(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }

            // BOTTOM ROW: 10 (Jail), 9..1, 0 (GO)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topBottomHeight)
            ) {
                BoardTileCell(
                    tile = state.tiles[10],
                    edge = BoardEdge.CORNER,
                    state = state,
                    isHighlighted = activePlayerPos == 10,
                    onClick = { onTileClick(10) },
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                )
                for (idx in 9 downTo 1) {
                    BoardTileCell(
                        tile = state.tiles[idx],
                        edge = BoardEdge.BOTTOM,
                        state = state,
                        isHighlighted = activePlayerPos == idx,
                        onClick = { onTileClick(idx) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                BoardTileCell(
                    tile = state.tiles[0],
                    edge = BoardEdge.CORNER,
                    state = state,
                    isHighlighted = activePlayerPos == 0,
                    onClick = { onTileClick(0) },
                    modifier = Modifier
                        .width(sideColWidth)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun BoardTileCell(
    tile: BoardTile,
    edge: BoardEdge,
    state: MonopolyUiState,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ownership: PropertyOwnership? = state.ownership[tile.index]
    val owner: Player? = ownership?.let { entry -> state.players.firstOrNull { it.id == entry.ownerId } }
    val playersHere = state.players.filter { !it.isBankrupt && it.position == tile.index }
    val tileLabel = BoardLocalization.tileName(tile.index, state.language)
    val currency = state.language.currency

    val tileBgBrush = when {
        isHighlighted -> Brush.verticalGradient(listOf(Color(0xFFFFF7CC), Color(0xFFFFE082)))
        tile.type == TileType.GO -> Brush.verticalGradient(listOf(Color(0xFFE3FCEC), Color(0xFFC2F5D7)))
        tile.type == TileType.GO_TO_JAIL -> Brush.verticalGradient(listOf(Color(0xFFFFE6EE), Color(0xFFFFC5D6)))
        tile.type == TileType.JAIL -> Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFDFB0)))
        tile.type == TileType.FREE_PARKING -> Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFBEE7FA)))
        else -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEEF2FB)))
    }

    val borderColor = if (isHighlighted) NeonCyan else Color(0xFFAEB8D6)
    val borderWidth = if (isHighlighted) 2.2.dp else 0.65.dp

    Box(
        modifier = modifier
            .background(tileBgBrush)
            .border(borderWidth, borderColor)
            .clickable(onClick = onClick)
            .testTag("board_tile_${tile.index}")
    ) {
        when (edge) {
            BoardEdge.CORNER -> CornerTileContent(
                tile = tile,
                label = tileLabel,
                currency = currency
            )

            BoardEdge.TOP -> Column(modifier = Modifier.fillMaxSize()) {
                OwnerRibbonHorizontal(ownerColor = owner?.color)
                TopBottomTileBody(
                    tile = tile,
                    label = tileLabel,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
                tile.colorGroup?.color?.let {
                    StreetStripeHorizontal(color = it, houses = ownership?.houses ?: 0)
                }
            }

            BoardEdge.BOTTOM -> Column(modifier = Modifier.fillMaxSize()) {
                tile.colorGroup?.color?.let {
                    StreetStripeHorizontal(color = it, houses = ownership?.houses ?: 0)
                }
                TopBottomTileBody(
                    tile = tile,
                    label = tileLabel,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
                OwnerRibbonHorizontal(ownerColor = owner?.color)
            }

            BoardEdge.LEFT -> Row(modifier = Modifier.fillMaxSize()) {
                OwnerRibbonVertical(ownerColor = owner?.color)
                LeftRightTileBody(
                    tile = tile,
                    label = tileLabel,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
                tile.colorGroup?.color?.let {
                    StreetStripeVertical(color = it, houses = ownership?.houses ?: 0)
                }
            }

            BoardEdge.RIGHT -> Row(modifier = Modifier.fillMaxSize()) {
                tile.colorGroup?.color?.let {
                    StreetStripeVertical(color = it, houses = ownership?.houses ?: 0)
                }
                LeftRightTileBody(
                    tile = tile,
                    label = tileLabel,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
                OwnerRibbonVertical(ownerColor = owner?.color)
            }
        }

        if (ownership?.isMortgaged == true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MortgageOverlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        if (playersHere.isNotEmpty()) {
            PlayerTokensRow(
                players = playersHere,
                activePlayerId = state.currentPlayer?.id,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(1.dp)
            )
        }
    }
}

@Composable
private fun OwnerRibbonHorizontal(ownerColor: Color?) {
    if (ownerColor != null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .background(ownerColor)
        )
    }
}

@Composable
private fun OwnerRibbonVertical(ownerColor: Color?) {
    if (ownerColor != null) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .background(ownerColor)
        )
    }
}

@Composable
private fun StreetStripeHorizontal(color: Color, houses: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
            .background(
                Brush.verticalGradient(
                    listOf(color, color.copy(alpha = 0.85f))
                )
            )
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (houses > 0) {
            if (houses >= 5) {
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 6.dp)
                        .background(HotelRed, RoundedCornerShape(1.5.dp))
                        .border(0.7.dp, Color.White, RoundedCornerShape(1.5.dp))
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    repeat(houses) {
                        Box(
                            modifier = Modifier
                                .size(5.5.dp)
                                .background(HouseGreen, RoundedCornerShape(1.dp))
                                .border(0.6.dp, Color.White, RoundedCornerShape(1.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreetStripeVertical(color: Color, houses: Int) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(8.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(color.copy(alpha = 0.88f), color)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (houses > 0) {
            if (houses >= 5) {
                Box(
                    modifier = Modifier
                        .size(width = 5.5.dp, height = 10.dp)
                        .background(HotelRed, RoundedCornerShape(1.5.dp))
                        .border(0.7.dp, Color.White, RoundedCornerShape(1.5.dp))
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    repeat(houses) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .background(HouseGreen, RoundedCornerShape(1.dp))
                                .border(0.5.dp, Color.White, RoundedCornerShape(1.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CornerTileContent(
    tile: BoardTile,
    label: String,
    currency: String
) {
    val icon = when (tile.type) {
        TileType.GO -> Icons.Rounded.Flag
        TileType.JAIL -> Icons.Rounded.Lock
        TileType.FREE_PARKING -> Icons.Rounded.LocalParking
        TileType.GO_TO_JAIL -> Icons.Rounded.Gavel
        else -> Icons.Rounded.Home
    }
    val tint = when (tile.type) {
        TileType.GO -> HouseGreen
        TileType.JAIL -> GroupOrange
        TileType.FREE_PARKING -> Color(0xFF0288D1)
        TileType.GO_TO_JAIL -> CrimsonBright
        else -> InkDark
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                lineHeight = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (tile.type == TileType.GO) {
                Text(
                    text = "+${currency}200",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HouseGreen
                )
            }
        }
    }
}

@Composable
private fun TopBottomTileBody(
    tile: BoardTile,
    label: String,
    currency: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        SpecialTileIcon(tile = tile, sizeDp = 14)

        Text(
            text = label,
            fontSize = 7.8.sp,
            lineHeight = 8.8.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        val priceText = when {
            tile.price > 0 -> "$currency${tile.price}"
            tile.taxAmount > 0 -> "-$currency${tile.taxAmount}"
            else -> ""
        }
        if (priceText.isNotEmpty()) {
            Text(
                text = priceText,
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (tile.taxAmount > 0) CrimsonBright else Color(0xFF394263),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LeftRightTileBody(
    tile: BoardTile,
    label: String,
    currency: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.weight(1f)
        ) {
            SpecialTileIcon(tile = tile, sizeDp = 12)
            Text(
                text = label,
                fontSize = 8.2.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val priceText = when {
            tile.price > 0 -> "$currency${tile.price}"
            tile.taxAmount > 0 -> "-$currency${tile.taxAmount}"
            else -> ""
        }
        if (priceText.isNotEmpty()) {
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = priceText,
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (tile.taxAmount > 0) CrimsonBright else Color(0xFF394263),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SpecialTileIcon(tile: BoardTile, sizeDp: Int) {
    val iconSize = sizeDp.dp
    when (tile.type) {
        TileType.CHANCE -> Icon(
            imageVector = Icons.Rounded.HelpOutline,
            contentDescription = null,
            tint = GroupOrange,
            modifier = Modifier.size(iconSize)
        )
        TileType.COMMUNITY_CHEST -> Icon(
            imageVector = Icons.Rounded.CardGiftcard,
            contentDescription = null,
            tint = Color(0xFF1E88E5),
            modifier = Modifier.size(iconSize)
        )
        TileType.RAILROAD -> Icon(
            imageVector = Icons.Rounded.DirectionsSubway,
            contentDescription = null,
            tint = InkDark,
            modifier = Modifier.size(iconSize)
        )
        TileType.UTILITY -> Icon(
            imageVector = if (tile.index == 12) Icons.Rounded.Bolt else Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = if (tile.index == 12) Color(0xFFFFAB00) else Color(0xFF00ACC1),
            modifier = Modifier.size(iconSize)
        )
        TileType.TAX -> Icon(
            imageVector = if (tile.index == 4) Icons.Rounded.Payments else Icons.Rounded.AccountBalance,
            contentDescription = null,
            tint = CrimsonCabinet,
            modifier = Modifier.size(iconSize)
        )
        else -> Unit
    }
}

@Composable
private fun PlayerTokensRow(
    players: List<Player>,
    activePlayerId: Int?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-4).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        players.forEach { p ->
            val isActive = p.id == activePlayerId
            Box(
                modifier = Modifier
                    .size(if (isActive) 21.dp else 18.dp)
                    .shadow(if (isActive) 6.dp else 3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(p.color)
                    .border(
                        width = if (isActive) 2.dp else 1.4.dp,
                        color = if (isActive) BrassGlow else Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = p.tokenShape.glyph,
                    fontSize = if (isActive) 10.5.sp else 9.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
