package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.localization.AppLanguage
import com.example.ui.theme.GroupBrown
import com.example.ui.theme.GroupDarkBlue
import com.example.ui.theme.GroupGreen
import com.example.ui.theme.GroupLightBlue
import com.example.ui.theme.GroupOrange
import com.example.ui.theme.GroupPink
import com.example.ui.theme.GroupRailroad
import com.example.ui.theme.GroupRed
import com.example.ui.theme.GroupUtility
import com.example.ui.theme.GroupYellow
import com.example.ui.theme.PlayerColor1
import com.example.ui.theme.PlayerColor2
import com.example.ui.theme.PlayerColor3
import com.example.ui.theme.PlayerColor4

enum class ColorGroup(val color: Color) {
    BROWN(GroupBrown),
    LIGHT_BLUE(GroupLightBlue),
    PINK(GroupPink),
    ORANGE(GroupOrange),
    RED(GroupRed),
    YELLOW(GroupYellow),
    GREEN(GroupGreen),
    DARK_BLUE(GroupDarkBlue),
    RAILROAD(GroupRailroad),
    UTILITY(GroupUtility)
}

enum class TileType {
    GO,
    PROPERTY,
    RAILROAD,
    UTILITY,
    TAX,
    CHANCE,
    COMMUNITY_CHEST,
    JAIL,
    FREE_PARKING,
    GO_TO_JAIL
}

data class BoardTile(
    val index: Int,
    val type: TileType,
    val colorGroup: ColorGroup? = null,
    val price: Int = 0,
    val baseRent: Int = 0,
    val houseRents: List<Int> = emptyList(), // 1..4 houses + 5th = hotel
    val houseCost: Int = 0,
    val mortgageValue: Int = 0,
    val taxAmount: Int = 0
) {
    val isPurchasable: Boolean
        get() = type == TileType.PROPERTY || type == TileType.RAILROAD || type == TileType.UTILITY
}

enum class TokenShape(val glyph: String) {
    CROWN("♛"),
    CAR("★"),
    DIAMOND("◆"),
    SHIP("▲")
}

data class Player(
    val id: Int,
    val name: String,
    val isBot: Boolean,
    val colorIndex: Int,
    val tokenShape: TokenShape,
    val money: Int = 1500,
    val position: Int = 0,
    val inJail: Boolean = false,
    val jailTurns: Int = 0,
    val getOutOfJailCards: Int = 0,
    val isBankrupt: Boolean = false
) {
    val color: Color
        get() = playerPalette[colorIndex % playerPalette.size]
}

val playerPalette = listOf(PlayerColor1, PlayerColor2, PlayerColor3, PlayerColor4)

data class PropertyOwnership(
    val ownerId: Int,
    val houses: Int = 0, // 0..4 houses, 5 = hotel
    val isMortgaged: Boolean = false
)

data class SlotResult(
    val reel1: Int = 2,
    val reel2: Int = 3,
    val reel3: Int = 2
) {
    val sum: Int get() = reel1 + reel2 + reel3
    val isTriple: Boolean get() = reel1 == reel2 && reel2 == reel3
    val isPairOrBetter: Boolean get() = reel1 == reel2 || reel2 == reel3 || reel1 == reel3
}

sealed class CardEffect {
    data class GainMoney(val amount: Int) : CardEffect()
    data class PayMoney(val amount: Int) : CardEffect()
    data class MoveTo(val tileIndex: Int, val collectGoIfPassed: Boolean = true) : CardEffect()
    data class MoveBack(val steps: Int) : CardEffect()
    data object GoToJail : CardEffect()
    data object GetOutOfJailCard : CardEffect()
    data class CollectFromAll(val amountPerPlayer: Int) : CardEffect()
    data class PayPerBuilding(val perHouse: Int, val perHotel: Int) : CardEffect()
}

data class GameCard(
    val id: Int,
    val isChance: Boolean,
    val effect: CardEffect
)

enum class TurnPhase {
    WAITING_TO_SPIN,
    SPINNING,
    MOVING,
    AWAITING_BUY_DECISION,
    SHOWING_CARD,
    TURN_COMPLETE,
    BANKRUPTCY_RISK,
    GAME_OVER
}

enum class GameScreenState {
    LOBBY,
    PLAYING
}

data class LobbyPlayerSlot(
    val index: Int,
    val isBot: Boolean
)

enum class GameMessageKey {
    READY_TO_SPIN,
    SPINNING_REELS,
    ROLLED_SUM,
    ROLLED_TRIPLE_EXTRA,
    PASSED_GO,
    JAIL_FREED_BY_SLOT,
    JAIL_STILL_TRAPPED,
    JAIL_AUTO_BAIL,
    JAIL_PAID_BAIL,
    JAIL_USED_CARD,
    SENT_TO_JAIL,
    THREE_TRIPLES_JAIL,
    BOUGHT_PROPERTY,
    SKIPPED_PROPERTY,
    PAID_RENT,
    PAID_TAX,
    LANDED_OWN_PROPERTY,
    LANDED_MORTGAGED,
    LANDED_FREE_PARKING,
    LANDED_JUST_VISITING,
    LANDED_GO,
    CANNOT_AFFORD_BUY,
    DRAWN_CHANCE,
    DRAWN_CHEST,
    NEEDS_FUNDS,
    PLAYER_BANKRUPT,
    PLAYER_WON
}

data class GameEventBanner(
    val key: GameMessageKey = GameMessageKey.READY_TO_SPIN,
    val actorName: String = "",
    val targetName: String = "",
    val tileIndex: Int? = null,
    val amount: Int = 0,
    val steps: Int = 0
)

data class MonopolyUiState(
    val language: AppLanguage = AppLanguage.RU,
    val screen: GameScreenState = GameScreenState.LOBBY,
    val lobbyPlayerCount: Int = 2,
    val lobbySlots: List<LobbyPlayerSlot> = listOf(
        LobbyPlayerSlot(0, isBot = false),
        LobbyPlayerSlot(1, isBot = true),
        LobbyPlayerSlot(2, isBot = true),
        LobbyPlayerSlot(3, isBot = true)
    ),
    val tiles: List<BoardTile> = ClassicBoardData.tiles,
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val ownership: Map<Int, PropertyOwnership> = emptyMap(),
    val slotResult: SlotResult = SlotResult(2, 3, 2),
    val spinGeneration: Int = 0,
    val isSlotSpinning: Boolean = false,
    val consecutiveTriples: Int = 0,
    val hasExtraTurn: Boolean = false,
    val turnPhase: TurnPhase = TurnPhase.WAITING_TO_SPIN,
    val activeCard: GameCard? = null,
    val pendingCreditorId: Int? = null,
    val selectedTileIndex: Int? = null,
    val showPropertyManager: Boolean = false,
    val showRulesDialog: Boolean = false,
    val eventBanner: GameEventBanner = GameEventBanner(),
    val winner: Player? = null
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)
}
