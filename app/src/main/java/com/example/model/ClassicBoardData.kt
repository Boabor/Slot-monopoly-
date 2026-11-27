package com.example.model

object ClassicBoardData {

    val tiles: List<BoardTile> = listOf(
        // Bottom row: 0 (GO) -> 10 (Jail)
        BoardTile(0, TileType.GO),
        BoardTile(1, TileType.PROPERTY, ColorGroup.BROWN, price = 60, baseRent = 2, houseRents = listOf(10, 30, 90, 160, 250), houseCost = 50, mortgageValue = 30),
        BoardTile(2, TileType.COMMUNITY_CHEST),
        BoardTile(3, TileType.PROPERTY, ColorGroup.BROWN, price = 60, baseRent = 4, houseRents = listOf(20, 60, 180, 320, 450), houseCost = 50, mortgageValue = 30),
        BoardTile(4, TileType.TAX, taxAmount = 200),
        BoardTile(5, TileType.RAILROAD, ColorGroup.RAILROAD, price = 200, baseRent = 25, mortgageValue = 100),
        BoardTile(6, TileType.PROPERTY, ColorGroup.LIGHT_BLUE, price = 100, baseRent = 6, houseRents = listOf(30, 90, 270, 400, 550), houseCost = 50, mortgageValue = 50),
        BoardTile(7, TileType.CHANCE),
        BoardTile(8, TileType.PROPERTY, ColorGroup.LIGHT_BLUE, price = 100, baseRent = 6, houseRents = listOf(30, 90, 270, 400, 550), houseCost = 50, mortgageValue = 50),
        BoardTile(9, TileType.PROPERTY, ColorGroup.LIGHT_BLUE, price = 120, baseRent = 8, houseRents = listOf(40, 100, 300, 450, 600), houseCost = 50, mortgageValue = 60),
        BoardTile(10, TileType.JAIL),

        // Left column: 11 -> 20 (Free Parking)
        BoardTile(11, TileType.PROPERTY, ColorGroup.PINK, price = 140, baseRent = 10, houseRents = listOf(50, 150, 450, 625, 750), houseCost = 100, mortgageValue = 70),
        BoardTile(12, TileType.UTILITY, ColorGroup.UTILITY, price = 150, baseRent = 4, mortgageValue = 75),
        BoardTile(13, TileType.PROPERTY, ColorGroup.PINK, price = 140, baseRent = 10, houseRents = listOf(50, 150, 450, 625, 750), houseCost = 100, mortgageValue = 70),
        BoardTile(14, TileType.PROPERTY, ColorGroup.PINK, price = 160, baseRent = 12, houseRents = listOf(60, 180, 500, 700, 900), houseCost = 100, mortgageValue = 80),
        BoardTile(15, TileType.RAILROAD, ColorGroup.RAILROAD, price = 200, baseRent = 25, mortgageValue = 100),
        BoardTile(16, TileType.PROPERTY, ColorGroup.ORANGE, price = 180, baseRent = 14, houseRents = listOf(70, 200, 550, 750, 950), houseCost = 100, mortgageValue = 90),
        BoardTile(17, TileType.COMMUNITY_CHEST),
        BoardTile(18, TileType.PROPERTY, ColorGroup.ORANGE, price = 180, baseRent = 14, houseRents = listOf(70, 200, 550, 750, 950), houseCost = 100, mortgageValue = 90),
        BoardTile(19, TileType.PROPERTY, ColorGroup.ORANGE, price = 200, baseRent = 16, houseRents = listOf(80, 220, 600, 800, 1000), houseCost = 100, mortgageValue = 100),
        BoardTile(20, TileType.FREE_PARKING),

        // Top row: 21 -> 30 (Go To Jail)
        BoardTile(21, TileType.PROPERTY, ColorGroup.RED, price = 220, baseRent = 18, houseRents = listOf(90, 250, 700, 875, 1050), houseCost = 150, mortgageValue = 110),
        BoardTile(22, TileType.CHANCE),
        BoardTile(23, TileType.PROPERTY, ColorGroup.RED, price = 220, baseRent = 18, houseRents = listOf(90, 250, 700, 875, 1050), houseCost = 150, mortgageValue = 110),
        BoardTile(24, TileType.PROPERTY, ColorGroup.RED, price = 240, baseRent = 20, houseRents = listOf(100, 300, 750, 925, 1100), houseCost = 150, mortgageValue = 120),
        BoardTile(25, TileType.RAILROAD, ColorGroup.RAILROAD, price = 200, baseRent = 25, mortgageValue = 100),
        BoardTile(26, TileType.PROPERTY, ColorGroup.YELLOW, price = 260, baseRent = 22, houseRents = listOf(110, 330, 800, 975, 1150), houseCost = 150, mortgageValue = 130),
        BoardTile(27, TileType.PROPERTY, ColorGroup.YELLOW, price = 260, baseRent = 22, houseRents = listOf(110, 330, 800, 975, 1150), houseCost = 150, mortgageValue = 130),
        BoardTile(28, TileType.UTILITY, ColorGroup.UTILITY, price = 150, baseRent = 4, mortgageValue = 75),
        BoardTile(29, TileType.PROPERTY, ColorGroup.YELLOW, price = 280, baseRent = 24, houseRents = listOf(120, 360, 850, 1025, 1200), houseCost = 150, mortgageValue = 140),
        BoardTile(30, TileType.GO_TO_JAIL),

        // Right column: 31 -> 39
        BoardTile(31, TileType.PROPERTY, ColorGroup.GREEN, price = 300, baseRent = 26, houseRents = listOf(130, 390, 900, 1100, 1275), houseCost = 200, mortgageValue = 150),
        BoardTile(32, TileType.PROPERTY, ColorGroup.GREEN, price = 300, baseRent = 26, houseRents = listOf(130, 390, 900, 1100, 1275), houseCost = 200, mortgageValue = 150),
        BoardTile(33, TileType.COMMUNITY_CHEST),
        BoardTile(34, TileType.PROPERTY, ColorGroup.GREEN, price = 320, baseRent = 28, houseRents = listOf(150, 450, 1000, 1200, 1400), houseCost = 200, mortgageValue = 160),
        BoardTile(35, TileType.RAILROAD, ColorGroup.RAILROAD, price = 200, baseRent = 25, mortgageValue = 100),
        BoardTile(36, TileType.CHANCE),
        BoardTile(37, TileType.PROPERTY, ColorGroup.DARK_BLUE, price = 350, baseRent = 35, houseRents = listOf(175, 500, 1100, 1300, 1500), houseCost = 200, mortgageValue = 175),
        BoardTile(38, TileType.TAX, taxAmount = 100),
        BoardTile(39, TileType.PROPERTY, ColorGroup.DARK_BLUE, price = 400, baseRent = 50, houseRents = listOf(200, 600, 1400, 1700, 2000), houseCost = 200, mortgageValue = 200)
    )

    val chanceDeck: List<GameCard> = listOf(
        GameCard(0, isChance = true, CardEffect.MoveTo(0, collectGoIfPassed = true)),
        GameCard(1, isChance = true, CardEffect.MoveTo(39, collectGoIfPassed = true)),
        GameCard(2, isChance = true, CardEffect.MoveTo(24, collectGoIfPassed = true)),
        GameCard(3, isChance = true, CardEffect.MoveTo(11, collectGoIfPassed = true)),
        GameCard(4, isChance = true, CardEffect.MoveBack(3)),
        GameCard(5, isChance = true, CardEffect.GainMoney(150)),
        GameCard(6, isChance = true, CardEffect.GainMoney(50)),
        GameCard(7, isChance = true, CardEffect.PayMoney(50)),
        GameCard(8, isChance = true, CardEffect.GoToJail),
        GameCard(9, isChance = true, CardEffect.GetOutOfJailCard),
        GameCard(10, isChance = true, CardEffect.PayPerBuilding(perHouse = 25, perHotel = 100))
    )

    val communityChestDeck: List<GameCard> = listOf(
        GameCard(100, isChance = false, CardEffect.MoveTo(0, collectGoIfPassed = true)),
        GameCard(101, isChance = false, CardEffect.GainMoney(200)),
        GameCard(102, isChance = false, CardEffect.GainMoney(100)),
        GameCard(103, isChance = false, CardEffect.GainMoney(50)),
        GameCard(104, isChance = false, CardEffect.GainMoney(25)),
        GameCard(105, isChance = false, CardEffect.PayMoney(50)),
        GameCard(106, isChance = false, CardEffect.PayMoney(100)),
        GameCard(107, isChance = false, CardEffect.GoToJail),
        GameCard(108, isChance = false, CardEffect.GetOutOfJailCard),
        GameCard(109, isChance = false, CardEffect.CollectFromAll(25))
    )

    fun tilesInGroup(group: ColorGroup): List<BoardTile> =
        tiles.filter { it.colorGroup == group }
}
