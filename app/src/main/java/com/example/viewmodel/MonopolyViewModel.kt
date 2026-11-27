package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.BoardTile
import com.example.model.CardEffect
import com.example.model.ClassicBoardData
import com.example.model.ColorGroup
import com.example.model.GameCard
import com.example.model.GameEventBanner
import com.example.model.GameMessageKey
import com.example.model.GameScreenState
import com.example.model.MonopolyUiState
import com.example.model.Player
import com.example.model.PropertyOwnership
import com.example.model.SlotResult
import com.example.model.TileType
import com.example.model.TokenShape
import com.example.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class MonopolyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MonopolyUiState())
    val uiState: StateFlow<MonopolyUiState> = _uiState.asStateFlow()

    private var turnJob: Job? = null
    private var chanceQueue: ArrayDeque<GameCard> = ArrayDeque()
    private var chestQueue: ArrayDeque<GameCard> = ArrayDeque()

    // --- Language & Lobby Controls ---

    fun setLanguage(language: AppLanguage) {
        _uiState.update { state ->
            val strings = AppStrings.forLanguage(language)
            val renamedPlayers = state.players.mapIndexed { idx, p ->
                val newName = if (p.isBot) strings.botDefaultName(idx + 1) else strings.playerDefaultName(idx + 1)
                p.copy(name = newName)
            }
            val currentName = renamedPlayers.getOrNull(state.currentPlayerIndex)?.name ?: state.eventBanner.actorName
            val updatedBanner = if (state.eventBanner.key == GameMessageKey.READY_TO_SPIN && renamedPlayers.isNotEmpty()) {
                state.eventBanner.copy(actorName = currentName)
            } else {
                state.eventBanner
            }
            state.copy(
                language = language,
                players = renamedPlayers,
                eventBanner = updatedBanner
            )
        }
    }

    fun setLobbyPlayerCount(count: Int) {
        val clamped = count.coerceIn(2, 4)
        _uiState.update { it.copy(lobbyPlayerCount = clamped) }
    }

    fun toggleLobbySlotBot(slotIndex: Int) {
        _uiState.update { state ->
            val updated = state.lobbySlots.map { slot ->
                if (slot.index == slotIndex) slot.copy(isBot = !slot.isBot) else slot
            }
            // Guarantee at least one human player if user didn't intend all bots? Allow any combo, even watch bots!
            state.copy(lobbySlots = updated)
        }
    }

    fun startGame() {
        turnJob?.cancel()
        val state = _uiState.value
        val strings = AppStrings.forLanguage(state.language)
        val shapes = TokenShape.entries
        val activeSlots = state.lobbySlots.take(state.lobbyPlayerCount)
        val players = activeSlots.mapIndexed { idx, slot ->
            Player(
                id = idx,
                name = if (slot.isBot) strings.botDefaultName(idx + 1) else strings.playerDefaultName(idx + 1),
                isBot = slot.isBot,
                colorIndex = idx,
                tokenShape = shapes[idx % shapes.size],
                money = 1500,
                position = 0
            )
        }
        chanceQueue = ArrayDeque(ClassicBoardData.chanceDeck.shuffled())
        chestQueue = ArrayDeque(ClassicBoardData.communityChestDeck.shuffled())

        _uiState.update {
            it.copy(
                screen = GameScreenState.PLAYING,
                players = players,
                currentPlayerIndex = 0,
                ownership = emptyMap(),
                slotResult = SlotResult(2, 3, 2),
                spinGeneration = 0,
                isSlotSpinning = false,
                consecutiveTriples = 0,
                hasExtraTurn = false,
                turnPhase = TurnPhase.WAITING_TO_SPIN,
                activeCard = null,
                pendingCreditorId = null,
                selectedTileIndex = null,
                showPropertyManager = false,
                showRulesDialog = false,
                winner = null,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.READY_TO_SPIN,
                    actorName = players.first().name
                )
            )
        }

        scheduleBotIfNeeded()
    }

    fun returnToLobby() {
        turnJob?.cancel()
        _uiState.update {
            it.copy(
                screen = GameScreenState.LOBBY,
                selectedTileIndex = null,
                showPropertyManager = false,
                activeCard = null,
                isSlotSpinning = false
            )
        }
    }

    // --- Dialog / Overlay Toggles ---

    fun selectTile(tileIndex: Int?) {
        _uiState.update { it.copy(selectedTileIndex = tileIndex) }
    }

    fun setShowPropertyManager(show: Boolean) {
        _uiState.update { it.copy(showPropertyManager = show) }
    }

    fun setShowRulesDialog(show: Boolean) {
        _uiState.update { it.copy(showRulesDialog = show) }
    }

    // --- Jail Pre-Spin Actions ---

    fun payJailBail() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.WAITING_TO_SPIN || !player.inJail || player.money < 50) return

        updatePlayer(player.id) {
            it.copy(money = it.money - 50, inJail = false, jailTurns = 0)
        }
        _uiState.update {
            it.copy(
                eventBanner = GameEventBanner(
                    key = GameMessageKey.JAIL_PAID_BAIL,
                    actorName = player.name,
                    amount = 50
                )
            )
        }
    }

    fun useJailCard() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.WAITING_TO_SPIN || !player.inJail || player.getOutOfJailCards <= 0) return

        updatePlayer(player.id) {
            it.copy(
                getOutOfJailCards = it.getOutOfJailCards - 1,
                inJail = false,
                jailTurns = 0
            )
        }
        _uiState.update {
            it.copy(
                eventBanner = GameEventBanner(
                    key = GameMessageKey.JAIL_USED_CARD,
                    actorName = player.name
                )
            )
        }
    }

    // --- Core Slot Machine Spin ---

    fun spinSlot() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        val canSpin = state.turnPhase == TurnPhase.WAITING_TO_SPIN ||
            (state.turnPhase == TurnPhase.TURN_COMPLETE && state.hasExtraTurn)
        if (!canSpin || state.isSlotSpinning || player.isBankrupt) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            executeSpinSequence(player)
        }
    }

    private suspend fun executeSpinSequence(initialPlayer: Player) {
        // Each of the 3 reels rolls 0..4 so the total sum is strictly 1..12 (re-roll only 0+0+0)
        var r1: Int
        var r2: Int
        var r3: Int
        do {
            r1 = Random.nextInt(0, 5)
            r2 = Random.nextInt(0, 5)
            r3 = Random.nextInt(0, 5)
        } while (r1 + r2 + r3 == 0)
        val result = SlotResult(reel1 = r1, reel2 = r2, reel3 = r3)

        _uiState.update {
            it.copy(
                slotResult = result,
                spinGeneration = it.spinGeneration + 1,
                isSlotSpinning = true,
                turnPhase = TurnPhase.SPINNING,
                hasExtraTurn = false,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.SPINNING_REELS,
                    actorName = initialPlayer.name
                )
            )
        }

        // Wait for 3-reel staggered spin animation to complete
        delay(if (initialPlayer.isBot) 850L else 1200L)

        _uiState.update { it.copy(isSlotSpinning = false) }
        val player = currentPlayerOrNull() ?: return

        // Handle Jail logic first
        if (player.inJail) {
            if (result.isPairOrBetter) {
                updatePlayer(player.id) { it.copy(inJail = false, jailTurns = 0) }
                _uiState.update {
                    it.copy(
                        consecutiveTriples = 0,
                        hasExtraTurn = false,
                        eventBanner = GameEventBanner(
                            key = GameMessageKey.JAIL_FREED_BY_SLOT,
                            actorName = player.name,
                            steps = result.sum
                        )
                    )
                }
                delay(350L)
                movePlayerSteps(player.id, result.sum)
            } else if (player.jailTurns >= 2) {
                // Third attempt failed -> automatic bail of 50 & move
                updatePlayer(player.id) {
                    it.copy(money = it.money - 50, inJail = false, jailTurns = 0)
                }
                _uiState.update {
                    it.copy(
                        consecutiveTriples = 0,
                        hasExtraTurn = false,
                        eventBanner = GameEventBanner(
                            key = GameMessageKey.JAIL_AUTO_BAIL,
                            actorName = player.name,
                            amount = 50
                        )
                    )
                }
                delay(400L)
                if (!checkSolvencyOrHandle(player.id, creditorId = null)) return
                movePlayerSteps(player.id, result.sum)
            } else {
                updatePlayer(player.id) { it.copy(jailTurns = it.jailTurns + 1) }
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.TURN_COMPLETE,
                        hasExtraTurn = false,
                        eventBanner = GameEventBanner(
                            key = GameMessageKey.JAIL_STILL_TRAPPED,
                            actorName = player.name
                        )
                    )
                }
                if (player.isBot) {
                    delay(600L)
                    endTurn()
                }
            }
            return
        }

        // Normal spin: check Triple Jackpot!
        val nextTriples = if (result.isTriple) _uiState.value.consecutiveTriples + 1 else 0
        if (nextTriples >= 3) {
            sendPlayerToJail(player.id, GameMessageKey.THREE_TRIPLES_JAIL)
            if (player.isBot) {
                delay(700L)
                endTurn()
            }
            return
        }

        val grantsExtraTurn = result.isTriple
        _uiState.update {
            it.copy(
                consecutiveTriples = nextTriples,
                hasExtraTurn = grantsExtraTurn,
                eventBanner = GameEventBanner(
                    key = if (grantsExtraTurn) GameMessageKey.ROLLED_TRIPLE_EXTRA else GameMessageKey.ROLLED_SUM,
                    actorName = player.name,
                    steps = result.sum
                )
            )
        }

        delay(if (player.isBot) 280L else 420L)
        movePlayerSteps(player.id, result.sum)
    }

    private suspend fun movePlayerSteps(playerId: Int, steps: Int) {
        _uiState.update { it.copy(turnPhase = TurnPhase.MOVING) }
        val isBot = playerById(playerId)?.isBot == true
        val stepDelay = if (isBot) 65L else 105L

        repeat(steps) {
            val p = playerById(playerId) ?: return
            val nextPos = (p.position + 1) % 40
            val passedGo = nextPos == 0
            updatePlayer(playerId) {
                it.copy(
                    position = nextPos,
                    money = if (passedGo) it.money + 200 else it.money
                )
            }
            if (passedGo) {
                _uiState.update {
                    it.copy(
                        eventBanner = GameEventBanner(
                            key = GameMessageKey.PASSED_GO,
                            actorName = p.name,
                            amount = 200
                        )
                    )
                }
            }
            delay(stepDelay)
        }

        val arrivedPlayer = playerById(playerId) ?: return
        resolveTileLanding(arrivedPlayer)
    }

    private suspend fun resolveTileLanding(player: Player) {
        val state = _uiState.value
        val tile = state.tiles[player.position]

        when (tile.type) {
            TileType.GO -> {
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.TURN_COMPLETE,
                        eventBanner = GameEventBanner(GameMessageKey.LANDED_GO, actorName = player.name)
                    )
                }
                finishBotStepIfNeeded(player)
            }

            TileType.FREE_PARKING -> {
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.TURN_COMPLETE,
                        eventBanner = GameEventBanner(GameMessageKey.LANDED_FREE_PARKING, actorName = player.name)
                    )
                }
                finishBotStepIfNeeded(player)
            }

            TileType.JAIL -> {
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.TURN_COMPLETE,
                        eventBanner = GameEventBanner(GameMessageKey.LANDED_JUST_VISITING, actorName = player.name)
                    )
                }
                finishBotStepIfNeeded(player)
            }

            TileType.GO_TO_JAIL -> {
                sendPlayerToJail(player.id, GameMessageKey.SENT_TO_JAIL)
                finishBotStepIfNeeded(player)
            }

            TileType.TAX -> {
                updatePlayer(player.id) { it.copy(money = it.money - tile.taxAmount) }
                _uiState.update {
                    it.copy(
                        eventBanner = GameEventBanner(
                            key = GameMessageKey.PAID_TAX,
                            actorName = player.name,
                            amount = tile.taxAmount
                        )
                    )
                }
                if (checkSolvencyOrHandle(player.id, creditorId = null)) {
                    _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                    finishBotStepIfNeeded(player)
                }
            }

            TileType.CHANCE, TileType.COMMUNITY_CHEST -> {
                val isChance = tile.type == TileType.CHANCE
                val card = drawCard(isChance)
                _uiState.update {
                    it.copy(
                        activeCard = card,
                        turnPhase = TurnPhase.SHOWING_CARD,
                        eventBanner = GameEventBanner(
                            key = if (isChance) GameMessageKey.DRAWN_CHANCE else GameMessageKey.DRAWN_CHEST,
                            actorName = player.name
                        )
                    )
                }
                if (player.isBot) {
                    delay(1000L)
                    acknowledgeCard()
                }
            }

            TileType.PROPERTY, TileType.RAILROAD, TileType.UTILITY -> {
                val ownerEntry = state.ownership[tile.index]
                when {
                    ownerEntry == null -> {
                        if (player.money >= tile.price) {
                            if (player.isBot) {
                                _uiState.update { it.copy(turnPhase = TurnPhase.AWAITING_BUY_DECISION) }
                                delay(450L)
                                if (shouldBotBuy(player, tile)) {
                                    buyCurrentProperty()
                                } else {
                                    skipCurrentProperty()
                                }
                            } else {
                                _uiState.update { it.copy(turnPhase = TurnPhase.AWAITING_BUY_DECISION) }
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    turnPhase = TurnPhase.TURN_COMPLETE,
                                    eventBanner = GameEventBanner(
                                        key = GameMessageKey.CANNOT_AFFORD_BUY,
                                        actorName = player.name,
                                        tileIndex = tile.index,
                                        amount = tile.price
                                    )
                                )
                            }
                            finishBotStepIfNeeded(player)
                        }
                    }

                    ownerEntry.ownerId == player.id -> {
                        _uiState.update {
                            it.copy(
                                turnPhase = TurnPhase.TURN_COMPLETE,
                                eventBanner = GameEventBanner(
                                    key = GameMessageKey.LANDED_OWN_PROPERTY,
                                    actorName = player.name,
                                    tileIndex = tile.index
                                )
                            )
                        }
                        finishBotStepIfNeeded(player)
                    }

                    ownerEntry.isMortgaged -> {
                        _uiState.update {
                            it.copy(
                                turnPhase = TurnPhase.TURN_COMPLETE,
                                eventBanner = GameEventBanner(
                                    key = GameMessageKey.LANDED_MORTGAGED,
                                    actorName = player.name,
                                    tileIndex = tile.index
                                )
                            )
                        }
                        finishBotStepIfNeeded(player)
                    }

                    else -> {
                        val rent = calculateRent(tile, ownerEntry, state.ownership, state.slotResult.sum)
                        val owner = playerById(ownerEntry.ownerId)
                        updatePlayer(player.id) { it.copy(money = it.money - rent) }
                        if (owner != null && !owner.isBankrupt) {
                            updatePlayer(owner.id) { it.copy(money = it.money + rent) }
                        }
                        _uiState.update {
                            it.copy(
                                eventBanner = GameEventBanner(
                                    key = GameMessageKey.PAID_RENT,
                                    actorName = player.name,
                                    targetName = owner?.name.orEmpty(),
                                    tileIndex = tile.index,
                                    amount = rent
                                )
                            )
                        }
                        if (checkSolvencyOrHandle(player.id, creditorId = ownerEntry.ownerId)) {
                            _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                            finishBotStepIfNeeded(player)
                        }
                    }
                }
            }
        }
    }

    // --- Buy / Skip Property Decisions ---

    fun buyCurrentProperty() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.AWAITING_BUY_DECISION) return
        val tile = state.tiles[player.position]
        if (!tile.isPurchasable || state.ownership.containsKey(tile.index) || player.money < tile.price) return

        updatePlayer(player.id) { it.copy(money = it.money - tile.price) }
        _uiState.update {
            it.copy(
                ownership = it.ownership + (tile.index to PropertyOwnership(ownerId = player.id)),
                turnPhase = TurnPhase.TURN_COMPLETE,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.BOUGHT_PROPERTY,
                    actorName = player.name,
                    tileIndex = tile.index,
                    amount = tile.price
                )
            )
        }
        if (player.isBot) {
            turnJob = viewModelScope.launch { finishBotStepIfNeeded(player) }
        }
    }

    fun skipCurrentProperty() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.AWAITING_BUY_DECISION) return
        val tile = state.tiles[player.position]

        _uiState.update {
            it.copy(
                turnPhase = TurnPhase.TURN_COMPLETE,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.SKIPPED_PROPERTY,
                    actorName = player.name,
                    tileIndex = tile.index
                )
            )
        }
        if (player.isBot) {
            turnJob = viewModelScope.launch { finishBotStepIfNeeded(player) }
        }
    }

    // --- Chance & Community Chest Resolution ---

    fun acknowledgeCard() {
        val state = _uiState.value
        val card = state.activeCard ?: return
        val player = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.SHOWING_CARD) return

        _uiState.update { it.copy(activeCard = null) }

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            applyCardEffect(player, card)
        }
    }

    private suspend fun applyCardEffect(player: Player, card: GameCard) {
        when (val effect = card.effect) {
            is CardEffect.GainMoney -> {
                updatePlayer(player.id) { it.copy(money = it.money + effect.amount) }
                _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                finishBotStepIfNeeded(player)
            }

            is CardEffect.PayMoney -> {
                updatePlayer(player.id) { it.copy(money = it.money - effect.amount) }
                if (checkSolvencyOrHandle(player.id, creditorId = null)) {
                    _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                    finishBotStepIfNeeded(player)
                }
            }

            is CardEffect.MoveTo -> {
                val p = playerById(player.id) ?: return
                val steps = if (effect.tileIndex >= p.position) {
                    effect.tileIndex - p.position
                } else {
                    40 - p.position + effect.tileIndex
                }
                if (steps == 0) {
                    if (effect.tileIndex == 0 && effect.collectGoIfPassed) {
                        updatePlayer(player.id) { it.copy(money = it.money + 200) }
                    }
                    _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                    finishBotStepIfNeeded(player)
                } else {
                    movePlayerSteps(player.id, steps)
                }
            }

            is CardEffect.MoveBack -> {
                val p = playerById(player.id) ?: return
                val target = (p.position - effect.steps + 40) % 40
                updatePlayer(player.id) { it.copy(position = target) }
                delay(220L)
                val updated = playerById(player.id) ?: return
                resolveTileLanding(updated)
            }

            CardEffect.GoToJail -> {
                sendPlayerToJail(player.id, GameMessageKey.SENT_TO_JAIL)
                finishBotStepIfNeeded(player)
            }

            CardEffect.GetOutOfJailCard -> {
                updatePlayer(player.id) { it.copy(getOutOfJailCards = it.getOutOfJailCards + 1) }
                _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                finishBotStepIfNeeded(player)
            }

            is CardEffect.CollectFromAll -> {
                val others = _uiState.value.players.filter { it.id != player.id && !it.isBankrupt }
                var collected = 0
                for (other in others) {
                    val paid = minOf(other.money.coerceAtLeast(0), effect.amountPerPlayer)
                    updatePlayer(other.id) { it.copy(money = it.money - paid) }
                    collected += paid
                }
                updatePlayer(player.id) { it.copy(money = it.money + collected) }
                _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                finishBotStepIfNeeded(player)
            }

            is CardEffect.PayPerBuilding -> {
                val owned = _uiState.value.ownership.values.filter { it.ownerId == player.id }
                val totalCost = owned.sumOf { prop ->
                    when {
                        prop.houses == 5 -> effect.perHotel
                        prop.houses > 0 -> prop.houses * effect.perHouse
                        else -> 0
                    }
                }
                if (totalCost > 0) {
                    updatePlayer(player.id) { it.copy(money = it.money - totalCost) }
                }
                if (checkSolvencyOrHandle(player.id, creditorId = null)) {
                    _uiState.update { it.copy(turnPhase = TurnPhase.TURN_COMPLETE) }
                    finishBotStepIfNeeded(player)
                }
            }
        }
    }

    // --- End Turn & Next Player ---

    fun endTurn() {
        val state = _uiState.value
        val current = state.currentPlayer ?: return
        if (state.turnPhase != TurnPhase.TURN_COMPLETE) return

        // If player earned an extra turn from Triple Jackpot and is not in jail/bankrupt
        if (state.hasExtraTurn && !current.inJail && !current.isBankrupt) {
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.WAITING_TO_SPIN,
                    eventBanner = GameEventBanner(
                        key = GameMessageKey.READY_TO_SPIN,
                        actorName = current.name
                    )
                )
            }
            scheduleBotIfNeeded()
            return
        }

        advanceToNextActivePlayer()
    }

    private fun advanceToNextActivePlayer() {
        val state = _uiState.value
        val activePlayers = state.players.filter { !it.isBankrupt }
        if (activePlayers.size <= 1) {
            val champ = activePlayers.firstOrNull()
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.GAME_OVER,
                    winner = champ,
                    eventBanner = GameEventBanner(
                        key = GameMessageKey.PLAYER_WON,
                        actorName = champ?.name.orEmpty()
                    )
                )
            }
            return
        }

        val total = state.players.size
        var nextIdx = (state.currentPlayerIndex + 1) % total
        while (state.players[nextIdx].isBankrupt) {
            nextIdx = (nextIdx + 1) % total
        }
        val nextPlayer = state.players[nextIdx]

        _uiState.update {
            it.copy(
                currentPlayerIndex = nextIdx,
                consecutiveTriples = 0,
                hasExtraTurn = false,
                pendingCreditorId = null,
                turnPhase = TurnPhase.WAITING_TO_SPIN,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.READY_TO_SPIN,
                    actorName = nextPlayer.name
                )
            )
        }

        scheduleBotIfNeeded()
    }

    // --- Property Management (Build, Sell, Mortgage, Unmortgage) ---

    fun ownsFullColorGroup(playerId: Int, group: ColorGroup): Boolean {
        val groupTiles = ClassicBoardData.tilesInGroup(group)
        if (groupTiles.isEmpty()) return false
        val ownership = _uiState.value.ownership
        return groupTiles.all { ownership[it.index]?.ownerId == playerId }
    }

    fun canBuildHouse(playerId: Int, tileIndex: Int): Boolean {
        val state = _uiState.value
        val player = playerById(playerId) ?: return false
        val tile = state.tiles.getOrNull(tileIndex) ?: return false
        if (tile.type != TileType.PROPERTY || tile.colorGroup == null) return false
        val prop = state.ownership[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.isMortgaged || prop.houses >= 5) return false
        if (player.money < tile.houseCost) return false
        if (!ownsFullColorGroup(playerId, tile.colorGroup)) return false

        val groupProps = ClassicBoardData.tilesInGroup(tile.colorGroup).mapNotNull { state.ownership[it.index] }
        if (groupProps.any { it.isMortgaged }) return false
        val minHouses = groupProps.minOfOrNull { it.houses } ?: 0
        return prop.houses <= minHouses
    }

    fun buildHouse(tileIndex: Int) {
        val player = currentPlayerOrNull() ?: return
        if (!canBuildHouse(player.id, tileIndex)) return
        val tile = _uiState.value.tiles[tileIndex]
        val prop = _uiState.value.ownership[tileIndex] ?: return

        updatePlayer(player.id) { it.copy(money = it.money - tile.houseCost) }
        _uiState.update {
            it.copy(
                ownership = it.ownership + (tileIndex to prop.copy(houses = prop.houses + 1))
            )
        }
    }

    fun canSellHouse(playerId: Int, tileIndex: Int): Boolean {
        val state = _uiState.value
        val tile = state.tiles.getOrNull(tileIndex) ?: return false
        if (tile.type != TileType.PROPERTY || tile.colorGroup == null) return false
        val prop = state.ownership[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.houses <= 0) return false

        val groupProps = ClassicBoardData.tilesInGroup(tile.colorGroup).mapNotNull { state.ownership[it.index] }
        val maxHouses = groupProps.maxOfOrNull { it.houses } ?: 0
        return prop.houses >= maxHouses
    }

    fun sellHouse(tileIndex: Int) {
        val player = currentPlayerOrNull() ?: return
        if (!canSellHouse(player.id, tileIndex)) return
        val tile = _uiState.value.tiles[tileIndex]
        val prop = _uiState.value.ownership[tileIndex] ?: return
        val refund = tile.houseCost / 2

        updatePlayer(player.id) { it.copy(money = it.money + refund) }
        _uiState.update {
            it.copy(
                ownership = it.ownership + (tileIndex to prop.copy(houses = prop.houses - 1))
            )
        }
        checkRecoveryFromDebt(player.id)
    }

    fun canMortgage(playerId: Int, tileIndex: Int): Boolean {
        val state = _uiState.value
        val tile = state.tiles.getOrNull(tileIndex) ?: return false
        val prop = state.ownership[tileIndex] ?: return false
        if (prop.ownerId != playerId || prop.isMortgaged || prop.houses > 0) return false
        if (tile.type == TileType.PROPERTY && tile.colorGroup != null) {
            val groupHasHouses = ClassicBoardData.tilesInGroup(tile.colorGroup).any {
                (state.ownership[it.index]?.houses ?: 0) > 0
            }
            if (groupHasHouses) return false
        }
        return true
    }

    fun mortgageProperty(tileIndex: Int) {
        val player = currentPlayerOrNull() ?: return
        if (!canMortgage(player.id, tileIndex)) return
        val tile = _uiState.value.tiles[tileIndex]
        val prop = _uiState.value.ownership[tileIndex] ?: return

        updatePlayer(player.id) { it.copy(money = it.money + tile.mortgageValue) }
        _uiState.update {
            it.copy(
                ownership = it.ownership + (tileIndex to prop.copy(isMortgaged = true))
            )
        }
        checkRecoveryFromDebt(player.id)
    }

    fun unmortgageCost(tile: BoardTile): Int = ((tile.mortgageValue * 11) + 9) / 10

    fun canUnmortgage(playerId: Int, tileIndex: Int): Boolean {
        val state = _uiState.value
        val player = playerById(playerId) ?: return false
        val tile = state.tiles.getOrNull(tileIndex) ?: return false
        val prop = state.ownership[tileIndex] ?: return false
        return prop.ownerId == playerId && prop.isMortgaged && player.money >= unmortgageCost(tile)
    }

    fun unmortgageProperty(tileIndex: Int) {
        val player = currentPlayerOrNull() ?: return
        if (!canUnmortgage(player.id, tileIndex)) return
        val tile = _uiState.value.tiles[tileIndex]
        val prop = _uiState.value.ownership[tileIndex] ?: return
        val cost = unmortgageCost(tile)

        updatePlayer(player.id) { it.copy(money = it.money - cost) }
        _uiState.update {
            it.copy(
                ownership = it.ownership + (tileIndex to prop.copy(isMortgaged = false))
            )
        }
    }

    fun declareBankruptcy() {
        val state = _uiState.value
        val player = state.currentPlayer ?: return
        executeBankruptcy(player.id, state.pendingCreditorId)
    }

    // --- Debt, Liquidation & Bankruptcy Helpers ---

    private fun checkRecoveryFromDebt(playerId: Int) {
        val state = _uiState.value
        if (state.turnPhase != TurnPhase.BANKRUPTCY_RISK) return
        val player = playerById(playerId) ?: return
        if (player.money >= 0) {
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.TURN_COMPLETE,
                    pendingCreditorId = null
                )
            }
        }
    }

    /** Returns true if player remains solvent; false if bankruptcy risk or bankrupt. */
    private suspend fun checkSolvencyOrHandle(playerId: Int, creditorId: Int?): Boolean {
        val player = playerById(playerId) ?: return false
        if (player.money >= 0) return true

        if (player.isBot) {
            autoLiquidateForBot(playerId)
            val updated = playerById(playerId) ?: return false
            if (updated.money >= 0) return true
            delay(500L)
            executeBankruptcy(playerId, creditorId)
            return false
        }

        // Human player: check if liquidating assets could possibly save them
        val maxRecoverable = calculateLiquidationValue(playerId)
        if (player.money + maxRecoverable < 0) {
            delay(500L)
            executeBankruptcy(playerId, creditorId)
            return false
        }

        _uiState.update {
            it.copy(
                turnPhase = TurnPhase.BANKRUPTCY_RISK,
                pendingCreditorId = creditorId,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.NEEDS_FUNDS,
                    actorName = player.name
                )
            )
        }
        return false
    }

    private fun calculateLiquidationValue(playerId: Int): Int {
        val state = _uiState.value
        var total = 0
        state.ownership.forEach { (tileIndex, prop) ->
            if (prop.ownerId == playerId) {
                val tile = state.tiles[tileIndex]
                if (prop.houses > 0) total += prop.houses * (tile.houseCost / 2)
                if (!prop.isMortgaged) total += tile.mortgageValue
            }
        }
        return total
    }

    private fun autoLiquidateForBot(playerId: Int) {
        // 1. Sell houses until solvent
        var safety = 0
        while ((playerById(playerId)?.money ?: 0) < 0 && safety++ < 60) {
            val sellable = _uiState.value.ownership.keys.firstOrNull { canSellHouse(playerId, it) }
            if (sellable != null) {
                sellHouse(sellable)
            } else {
                val mortgageable = _uiState.value.ownership.keys.firstOrNull { canMortgage(playerId, it) }
                if (mortgageable != null) {
                    mortgageProperty(mortgageable)
                } else {
                    break
                }
            }
        }
    }

    private fun executeBankruptcy(playerId: Int, creditorId: Int?) {
        val player = playerById(playerId) ?: return
        val newOwnership = _uiState.value.ownership.toMutableMap()
        val iterator = newOwnership.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value.ownerId == playerId) {
                if (creditorId != null && playerById(creditorId)?.isBankrupt == false) {
                    entry.setValue(entry.value.copy(ownerId = creditorId, houses = 0))
                } else {
                    iterator.remove()
                }
            }
        }

        updatePlayer(playerId) { it.copy(money = 0, isBankrupt = true, inJail = false) }
        _uiState.update {
            it.copy(
                ownership = newOwnership,
                pendingCreditorId = null,
                hasExtraTurn = false,
                showPropertyManager = false,
                eventBanner = GameEventBanner(
                    key = GameMessageKey.PLAYER_BANKRUPT,
                    actorName = player.name
                )
            )
        }

        advanceToNextActivePlayer()
    }

    // --- Bot Decision Helpers ---

    private fun scheduleBotIfNeeded() {
        val state = _uiState.value
        if (state.screen != GameScreenState.PLAYING || state.turnPhase == TurnPhase.GAME_OVER) return
        val player = state.currentPlayer ?: return
        if (!player.isBot || player.isBankrupt) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            delay(480L)
            val fresh = currentPlayerOrNull() ?: return@launch
            if (fresh.inJail) {
                if (fresh.getOutOfJailCards > 0) {
                    useJailCard()
                    delay(300L)
                } else if (fresh.money >= 250) {
                    payJailBail()
                    delay(300L)
                }
            }
            botManageProperties(fresh.id)
            spinSlot()
        }
    }

    private suspend fun finishBotStepIfNeeded(player: Player) {
        if (!player.isBot) return
        botManageProperties(player.id)
        delay(550L)
        if (_uiState.value.turnPhase == TurnPhase.TURN_COMPLETE) {
            endTurn()
        }
    }

    private fun shouldBotBuy(player: Player, tile: BoardTile): Boolean {
        val remaining = player.money - tile.price
        if (remaining >= 120) return true
        // Always stretch to finish a color group
        val group = tile.colorGroup
        if (group != null && tile.type == TileType.PROPERTY) {
            val groupTiles = ClassicBoardData.tilesInGroup(group)
            val alreadyOwned = groupTiles.count { _uiState.value.ownership[it.index]?.ownerId == player.id }
            if (alreadyOwned == groupTiles.size - 1 && remaining >= 20) return true
        }
        return remaining >= 50
    }

    private fun botManageProperties(botId: Int) {
        // Unmortgage if rich
        val bot0 = playerById(botId) ?: return
        if (bot0.money >= 400) {
            val mortgaged = _uiState.value.ownership.keys.firstOrNull { canUnmortgage(botId, it) }
            if (mortgaged != null) unmortgageProperty(mortgaged)
        }
        // Build houses if holds monopoly and keeps safety buffer
        var built = 0
        while (built < 3) {
            val bot = playerById(botId) ?: break
            val candidate = _uiState.value.ownership.keys.firstOrNull { idx ->
                val cost = _uiState.value.tiles[idx].houseCost
                canBuildHouse(botId, idx) && (bot.money - cost >= 180)
            } ?: break
            buildHouse(candidate)
            built++
        }
    }

    // --- Rent & Utility Calculations ---

    fun calculateRent(
        tile: BoardTile,
        ownershipEntry: PropertyOwnership,
        allOwnership: Map<Int, PropertyOwnership>,
        lastSlotSum: Int
    ): Int {
        if (ownershipEntry.isMortgaged) return 0
        return when (tile.type) {
            TileType.PROPERTY -> {
                if (ownershipEntry.houses > 0) {
                    tile.houseRents.getOrElse(ownershipEntry.houses - 1) { tile.baseRent }
                } else {
                    val group = tile.colorGroup
                    val ownsAll = group != null && ClassicBoardData.tilesInGroup(group).all {
                        val prop = allOwnership[it.index]
                        prop?.ownerId == ownershipEntry.ownerId && !prop.isMortgaged
                    }
                    if (ownsAll) tile.baseRent * 2 else tile.baseRent
                }
            }

            TileType.RAILROAD -> {
                val count = ClassicBoardData.tilesInGroup(ColorGroup.RAILROAD).count {
                    val prop = allOwnership[it.index]
                    prop?.ownerId == ownershipEntry.ownerId && !prop.isMortgaged
                }.coerceAtLeast(1)
                25 * (1 shl (count - 1))
            }

            TileType.UTILITY -> {
                val count = ClassicBoardData.tilesInGroup(ColorGroup.UTILITY).count {
                    val prop = allOwnership[it.index]
                    prop?.ownerId == ownershipEntry.ownerId && !prop.isMortgaged
                }
                val multiplier = if (count >= 2) 10 else 4
                multiplier * lastSlotSum.coerceAtLeast(1)
            }

            else -> 0
        }
    }

    // --- Internal State Utilities ---

    private fun drawCard(isChance: Boolean): GameCard {
        val queue = if (isChance) chanceQueue else chestQueue
        if (queue.isEmpty()) {
            val source = if (isChance) ClassicBoardData.chanceDeck else ClassicBoardData.communityChestDeck
            queue.addAll(source.shuffled())
        }
        val drawn = queue.removeFirst()
        queue.addLast(drawn)
        return drawn
    }

    private fun sendPlayerToJail(playerId: Int, messageKey: GameMessageKey) {
        val player = playerById(playerId) ?: return
        updatePlayer(playerId) {
            it.copy(position = 10, inJail = true, jailTurns = 0)
        }
        _uiState.update {
            it.copy(
                consecutiveTriples = 0,
                hasExtraTurn = false,
                turnPhase = TurnPhase.TURN_COMPLETE,
                eventBanner = GameEventBanner(key = messageKey, actorName = player.name)
            )
        }
    }

    private fun currentPlayerOrNull(): Player? = _uiState.value.currentPlayer

    private fun playerById(playerId: Int): Player? =
        _uiState.value.players.firstOrNull { it.id == playerId }

    private fun updatePlayer(playerId: Int, transform: (Player) -> Player) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { if (it.id == playerId) transform(it) else it }
            )
        }
    }
}
