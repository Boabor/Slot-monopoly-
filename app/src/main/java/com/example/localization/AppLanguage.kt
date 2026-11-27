package com.example.localization

import com.example.model.GameEventBanner
import com.example.model.GameMessageKey

enum class AppLanguage(val code: String, val nativeLabel: String, val currency: String) {
    RU("RU", "Русский", "₽"),
    EN("EN", "English", "$"),
    ES("ES", "Español", "€"),
    DE("DE", "Deutsch", "€"),
    FR("FR", "Français", "€")
}

data class LocalizedStrings(
    val appTitle: String,
    val appSubtitle: String,
    val playersLabel: String,
    val human: String,
    val bot: String,
    val playerDefaultName: (Int) -> String,
    val botDefaultName: (Int) -> String,
    val playButton: String,
    val rulesButton: String,
    val spinButton: String,
    val spinningLabel: String,
    val spinAgainButton: String,
    val endTurnButton: String,
    val buyButton: String,
    val skipButton: String,
    val payBailButton: String,
    val useJailCardButton: String,
    val propertiesButton: String,
    val menuButton: String,
    val bankruptButton: String,
    val continueButton: String,
    val closeButton: String,
    val playAgainButton: String,
    val slotTitle: String,
    val stepsUnit: String,
    val tripleJackpotBadge: String,
    val inJailTag: String,
    val bankruptTag: String,
    val chanceTitle: String,
    val chestTitle: String,
    val propertiesDialogTitle: String,
    val noPropertiesHint: String,
    val buildHouse: String,
    val buildHotel: String,
    val sellHouse: String,
    val mortgage: String,
    val unmortgage: String,
    val mortgagedTag: String,
    val ownerLabel: String,
    val unownedLabel: String,
    val priceLabel: String,
    val baseRentLabel: String,
    val monopolyRentLabel: String,
    val houseCostLabel: String,
    val mortgageValueLabel: String,
    val housesLabel: String,
    val hotelLabel: String,
    val railroadRentHint: String,
    val utilityRentHint: String,
    val rulesTitle: String,
    val rulesBullets: List<String>,
    val victoryTitle: String,
    val victorySubtitle: (String) -> String,
    val newGameConfirmTitle: String,
    val newGameConfirmBody: String,
    val confirmYes: String,
    val confirmCancel: String
)

object AppStrings {
    fun forLanguage(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.RU -> LocalizedStrings(
            appTitle = "МОНОПОЛИЯ СЛОТ",
            appSubtitle = "Классическая монополия со слот-машиной",
            playersLabel = "Игроки",
            human = "Игрок",
            bot = "Бот",
            playerDefaultName = { i -> if (i == 1) "Вы" else "Игрок $i" },
            botDefaultName = { i -> "Бот $i" },
            playButton = "ИГРАТЬ",
            rulesButton = "Правила",
            spinButton = "КРУТИТЬ",
            spinningLabel = "ВРАЩЕНИЕ...",
            spinAgainButton = "ЕЩЁ РАЗ!",
            endTurnButton = "ЗАВЕРШИТЬ ХОД",
            buyButton = "КУПИТЬ",
            skipButton = "ПРОПУСТИТЬ",
            payBailButton = "ВЫЙТИ",
            useJailCardButton = "КАРТА ВЫХОДА",
            propertiesButton = "Активы",
            menuButton = "Меню",
            bankruptButton = "БАНКРОТСТВО",
            continueButton = "ПОНЯТНО",
            closeButton = "Закрыть",
            playAgainButton = "НОВАЯ ИГРА",
            slotTitle = "СЛОТ ХОДА",
            stepsUnit = "КЛ.",
            tripleJackpotBadge = "ДЖЕКПОТ! +ХОД",
            inJailTag = "ТЮРЬМА",
            bankruptTag = "БАНКРОТ",
            chanceTitle = "ШАНС",
            chestTitle = "КАЗНА",
            propertiesDialogTitle = "Ваша недвижимость",
            noPropertiesHint = "У вас пока нет купленных улиц. Крутите слот и скупайте участки!",
            buildHouse = "+ Дом",
            buildHotel = "+ Отель",
            sellHouse = "Продать дом",
            mortgage = "Заложить",
            unmortgage = "Выкупить",
            mortgagedTag = "ЗАЛОГ",
            ownerLabel = "Владелец",
            unownedLabel = "Свободно",
            priceLabel = "Цена",
            baseRentLabel = "Аренда",
            monopolyRentLabel = "С монополией",
            houseCostLabel = "Цена дома",
            mortgageValueLabel = "Залог",
            housesLabel = "Дома",
            hotelLabel = "Отель",
            railroadRentHint = "25 / 50 / 100 / 200 за 1–4 вокзала",
            utilityRentHint = "4× или 10× от суммы слота",
            rulesTitle = "Как играть",
            rulesBullets = listOf(
                "Вместо кубиков крутите 3-барабанный аркадный слот (числа 0–4). Сумма трёх барабанов от 1 до 12 — количество клеток вашего хода.",
                "Три одинаковых числа (Джекпот) дают дополнительный ход! Но 3 джекпота подряд отправляют в тюрьму.",
                "В тюрьме пара или тройка одинаковых чисел освобождает вас, либо заплатите 50 до вращения.",
                "Соберите все улицы одного цвета, чтобы строить дома и отели и брать максимальную аренду.",
                "Нажмите на любую клетку поля, чтобы посмотреть её карточку."
            ),
            victoryTitle = "ПОБЕДА!",
            victorySubtitle = { name -> "$name стал главным монополистом!" },
            newGameConfirmTitle = "Выйти в меню?",
            newGameConfirmBody = "Текущая партия будет завершена.",
            confirmYes = "Выйти",
            confirmCancel = "Отмена"
        )

        AppLanguage.EN -> LocalizedStrings(
            appTitle = "MONOPOLY SLOT",
            appSubtitle = "Classic board game powered by a 3-reel slot machine",
            playersLabel = "Players",
            human = "Human",
            bot = "Bot",
            playerDefaultName = { i -> if (i == 1) "You" else "Player $i" },
            botDefaultName = { i -> "Bot $i" },
            playButton = "PLAY",
            rulesButton = "Rules",
            spinButton = "SPIN",
            spinningLabel = "SPINNING...",
            spinAgainButton = "SPIN AGAIN!",
            endTurnButton = "END TURN",
            buyButton = "BUY",
            skipButton = "SKIP",
            payBailButton = "PAY BAIL",
            useJailCardButton = "USE FREE CARD",
            propertiesButton = "Assets",
            menuButton = "Menu",
            bankruptButton = "BANKRUPT",
            continueButton = "OK",
            closeButton = "Close",
            playAgainButton = "PLAY AGAIN",
            slotTitle = "MOVE SLOT",
            stepsUnit = "STEPS",
            tripleJackpotBadge = "TRIPLE! +TURN",
            inJailTag = "JAIL",
            bankruptTag = "OUT",
            chanceTitle = "CHANCE",
            chestTitle = "COMMUNITY CHEST",
            propertiesDialogTitle = "Your Properties",
            noPropertiesHint = "No properties yet. Spin the slot and buy streets!",
            buildHouse = "+ House",
            buildHotel = "+ Hotel",
            sellHouse = "Sell House",
            mortgage = "Mortgage",
            unmortgage = "Redeem",
            mortgagedTag = "MORTGAGED",
            ownerLabel = "Owner",
            unownedLabel = "For Sale",
            priceLabel = "Price",
            baseRentLabel = "Base Rent",
            monopolyRentLabel = "Full Set",
            houseCostLabel = "House Cost",
            mortgageValueLabel = "Mortgage",
            housesLabel = "Houses",
            hotelLabel = "Hotel",
            railroadRentHint = "25 / 50 / 100 / 200 for 1–4 railroads",
            utilityRentHint = "4× or 10× the slot sum",
            rulesTitle = "How to Play",
            rulesBullets = listOf(
                "Instead of dice, spin the 3-reel arcade slot (0–4). The total sum from 1 to 12 is how many spaces you move.",
                "Rolling 3 matching reels (Triple Jackpot) grants an extra spin! Three triples in a row send you to Jail.",
                "In Jail, spin a pair or triple to break free, or pay 50 before spinning.",
                "Collect a full color set to build houses & hotels and charge huge rent.",
                "Tap any tile on the board to inspect its deed."
            ),
            victoryTitle = "VICTORY!",
            victorySubtitle = { name -> "$name owns the board!" },
            newGameConfirmTitle = "Return to menu?",
            newGameConfirmBody = "The current game will end.",
            confirmYes = "Leave",
            confirmCancel = "Cancel"
        )

        AppLanguage.ES -> LocalizedStrings(
            appTitle = "MONOPOLIO SLOT",
            appSubtitle = "Monopolio clásico con máquina tragamonedas",
            playersLabel = "Jugadores",
            human = "Humano",
            bot = "Bot",
            playerDefaultName = { i -> if (i == 1) "Tú" else "Jugador $i" },
            botDefaultName = { i -> "Bot $i" },
            playButton = "JUGAR",
            rulesButton = "Reglas",
            spinButton = "GIRAR",
            spinningLabel = "GIRANDO...",
            spinAgainButton = "¡OTRO GIRO!",
            endTurnButton = "TERMINAR TURNO",
            buyButton = "COMPRAR",
            skipButton = "PASAR",
            payBailButton = "PAGAR",
            useJailCardButton = "USAR TARJETA",
            propertiesButton = "Propiedades",
            menuButton = "Menú",
            bankruptButton = "BANCARROTA",
            continueButton = "VALE",
            closeButton = "Cerrar",
            playAgainButton = "NUEVA PARTIDA",
            slotTitle = "TRAGAMONEDAS",
            stepsUnit = "CAS.",
            tripleJackpotBadge = "¡TRIPLE! +TURNO",
            inJailTag = "CÁRCEL",
            bankruptTag = "FUERA",
            chanceTitle = "SUERTE",
            chestTitle = "CAJA COMÚN",
            propertiesDialogTitle = "Tus Propiedades",
            noPropertiesHint = "Aún no tienes propiedades. ¡Gira los rodillos y compra calles!",
            buildHouse = "+ Casa",
            buildHotel = "+ Hotel",
            sellHouse = "Vender casa",
            mortgage = "Hipotecar",
            unmortgage = "Levantar",
            mortgagedTag = "HIPOTECA",
            ownerLabel = "Dueño",
            unownedLabel = "En venta",
            priceLabel = "Precio",
            baseRentLabel = "Alquiler",
            monopolyRentLabel = "Grupo completo",
            houseCostLabel = "Casa",
            mortgageValueLabel = "Hipoteca",
            housesLabel = "Casas",
            hotelLabel = "Hotel",
            railroadRentHint = "25 / 50 / 100 / 200 por 1–4 estaciones",
            utilityRentHint = "4× o 10× la suma del slot",
            rulesTitle = "Cómo jugar",
            rulesBullets = listOf(
                "En lugar de dados, gira los 3 rodillos arcade (0–4). La suma de 1 a 12 es el número de casillas que avanzas.",
                "¡Tres números iguales (Triple) te dan un giro extra! Tres triples seguidos te llevan a la cárcel.",
                "En la cárcel, saca un par o triple para salir gratis, o paga 50 antes de girar.",
                "Reúne un grupo de color completo para construir casas y hoteles.",
                "Toca cualquier casilla del tablero para ver sus detalles."
            ),
            victoryTitle = "¡VICTORIA!",
            victorySubtitle = { name -> "¡$name conquistó el tablero!" },
            newGameConfirmTitle = "¿Volver al menú?",
            newGameConfirmBody = "La partida actual terminará.",
            confirmYes = "Salir",
            confirmCancel = "Cancelar"
        )

        AppLanguage.DE -> LocalizedStrings(
            appTitle = "MONOPOLY SLOT",
            appSubtitle = "Klassisches Monopoly mit Spielautomat",
            playersLabel = "Spieler",
            human = "Mensch",
            bot = "Bot",
            playerDefaultName = { i -> if (i == 1) "Du" else "Spieler $i" },
            botDefaultName = { i -> "Bot $i" },
            playButton = "SPIELEN",
            rulesButton = "Regeln",
            spinButton = "DREHEN",
            spinningLabel = "DREHT...",
            spinAgainButton = "NOCHMAL!",
            endTurnButton = "ZUG BEENDEN",
            buyButton = "KAUFEN",
            skipButton = "WEITER",
            payBailButton = "ZAHLEN",
            useJailCardButton = "FREIKARTE",
            propertiesButton = "Besitz",
            menuButton = "Menü",
            bankruptButton = "INSOLVENZ",
            continueButton = "OK",
            closeButton = "Schließen",
            playAgainButton = "NEUES SPIEL",
            slotTitle = "ZUG-AUTOMAT",
            stepsUnit = "FELD.",
            tripleJackpotBadge = "DRILLING! +ZUG",
            inJailTag = "HAFT",
            bankruptTag = "RAUS",
            chanceTitle = "EREIGNIS",
            chestTitle = "GEMEINSCHAFT",
            propertiesDialogTitle = "Dein Besitz",
            noPropertiesHint = "Noch keine Straßen. Drehe die Walzen und kaufe Grundstücke!",
            buildHouse = "+ Haus",
            buildHotel = "+ Hotel",
            sellHouse = "Haus verk.",
            mortgage = "Belasten",
            unmortgage = "Auslösen",
            mortgagedTag = "BELASTET",
            ownerLabel = "Besitzer",
            unownedLabel = "Frei",
            priceLabel = "Preis",
            baseRentLabel = "Miete",
            monopolyRentLabel = "Alle Farben",
            houseCostLabel = "Hauspreis",
            mortgageValueLabel = "Hypothek",
            housesLabel = "Häuser",
            hotelLabel = "Hotel",
            railroadRentHint = "25 / 50 / 100 / 200 für 1–4 Bahnhöfe",
            utilityRentHint = "4× oder 10× der Walzensumme",
            rulesTitle = "Spielregeln",
            rulesBullets = listOf(
                "Statt Würfeln drehst du die 3 Arcade-Walzen (0–4). Die Summe von 1 bis 12 ergibt deine Schrittzahl.",
                "Ein Drilling (3 gleiche Zahlen) gibt einen Extrazug! Drei Drillinge in Folge führen ins Gefängnis.",
                "Im Gefängnis befreit ein Paar oder Drilling, oder zahle 50 vor dem Drehen.",
                "Sammle alle Straßen einer Farbe, um Häuser und Hotels zu bauen.",
                "Tippe auf ein Spielfeld, um seine Karte anzuzeigen."
            ),
            victoryTitle = "SIEG!",
            victorySubtitle = { name -> "$name hat das Spiel gewonnen!" },
            newGameConfirmTitle = "Zurück zum Menü?",
            newGameConfirmBody = "Das aktuelle Spiel wird beendet.",
            confirmYes = "Verlassen",
            confirmCancel = "Abbrechen"
        )

        AppLanguage.FR -> LocalizedStrings(
            appTitle = "MONOPOLY SLOT",
            appSubtitle = "Monopoly classique avec machine à sous",
            playersLabel = "Joueurs",
            human = "Humain",
            bot = "Bot",
            playerDefaultName = { i -> if (i == 1) "Vous" else "Joueur $i" },
            botDefaultName = { i -> "Bot $i" },
            playButton = "JOUER",
            rulesButton = "Règles",
            spinButton = "LANCER",
            spinningLabel = "ROTATION...",
            spinAgainButton = "RELANCER !",
            endTurnButton = "FIN DU TOUR",
            buyButton = "ACHETER",
            skipButton = "PASSER",
            payBailButton = "PAYER",
            useJailCardButton = "CARTE LIBRE",
            propertiesButton = "Biens",
            menuButton = "Menu",
            bankruptButton = "FAILLITE",
            continueButton = "OK",
            closeButton = "Fermer",
            playAgainButton = "REJOUER",
            slotTitle = "MACHINE À SOUS",
            stepsUnit = "CASES",
            tripleJackpotBadge = "TRIPLE ! +TOUR",
            inJailTag = "PRISON",
            bankruptTag = "ÉLIM.",
            chanceTitle = "CHANCE",
            chestTitle = "CAISSE COMM.",
            propertiesDialogTitle = "Vos Propriétés",
            noPropertiesHint = "Aucune propriété. Lancez la machine et achetez des rues !",
            buildHouse = "+ Maison",
            buildHotel = "+ Hôtel",
            sellHouse = "Vendre",
            mortgage = "Hypothéquer",
            unmortgage = "Racheter",
            mortgagedTag = "HYPOTHÈQUE",
            ownerLabel = "Propriétaire",
            unownedLabel = "À vendre",
            priceLabel = "Prix",
            baseRentLabel = "Loyer",
            monopolyRentLabel = "Monopole",
            houseCostLabel = "Prix maison",
            mortgageValueLabel = "Hypothèque",
            housesLabel = "Maisons",
            hotelLabel = "Hôtel",
            railroadRentHint = "25 / 50 / 100 / 200 pour 1–4 gares",
            utilityRentHint = "4× ou 10× la somme des rouleaux",
            rulesTitle = "Règles du jeu",
            rulesBullets = listOf(
                "Au lieu des dés, lancez les 3 rouleaux arcade (0–4). La somme de 1 à 12 indique votre nombre de cases.",
                "Un Triple (3 chiffres identiques) offre un tour bonus ! Trois triples de suite envoient en prison.",
                "En prison, obtenez une paire ou un triple pour sortir, ou payez 50 avant de lancer.",
                "Réunissez toute une couleur pour bâtir des maisons et des hôtels.",
                "Touchez n'importe quelle case pour voir sa fiche."
            ),
            victoryTitle = "VICTOIRE !",
            victorySubtitle = { name -> "$name remporte la partie !" },
            newGameConfirmTitle = "Retour au menu ?",
            newGameConfirmBody = "La partie en cours sera perdue.",
            confirmYes = "Quitter",
            confirmCancel = "Annuler"
        )
    }

    fun formatMoney(amount: Int, lang: AppLanguage): String = "${lang.currency}$amount"

    fun formatEvent(banner: GameEventBanner, lang: AppLanguage): String {
        val tile = banner.tileIndex?.let { BoardLocalization.tileName(it, lang) } ?: ""
        val money = formatMoney(banner.amount, lang)
        val a = banner.actorName
        val t = banner.targetName
        val s = banner.steps
        return when (lang) {
            AppLanguage.RU -> when (banner.key) {
                GameMessageKey.READY_TO_SPIN -> "Ход игрока $a — крутите слот!"
                GameMessageKey.SPINNING_REELS -> "$a запускает барабаны..."
                GameMessageKey.ROLLED_SUM -> "$a: выпало $s кл."
                GameMessageKey.ROLLED_TRIPLE_EXTRA -> "$a: ДЖЕКПОТ ($s кл.)! Доп. ход!"
                GameMessageKey.PASSED_GO -> "$a прошёл Старт: +$money"
                GameMessageKey.JAIL_FREED_BY_SLOT -> "$a вышел из тюрьмы! Ход на $s кл."
                GameMessageKey.JAIL_STILL_TRAPPED -> "$a остаётся в тюрьме"
                GameMessageKey.JAIL_AUTO_BAIL -> "$a заплатил залог $money и вышел"
                GameMessageKey.JAIL_PAID_BAIL -> "$a вышел из тюрьмы за $money"
                GameMessageKey.JAIL_USED_CARD -> "$a использовал карту освобождения"
                GameMessageKey.SENT_TO_JAIL -> "$a отправляется в тюрьму!"
                GameMessageKey.THREE_TRIPLES_JAIL -> "$a: 3 джекпота подряд — в тюрьму!"
                GameMessageKey.BOUGHT_PROPERTY -> "$a купил «$tile» за $money"
                GameMessageKey.SKIPPED_PROPERTY -> "$a пропустил покупку «$tile»"
                GameMessageKey.PAID_RENT -> "$a заплатил $money аренды ($t)"
                GameMessageKey.PAID_TAX -> "$a заплатил налог $money"
                GameMessageKey.LANDED_OWN_PROPERTY -> "$a на своей улице «$tile»"
                GameMessageKey.LANDED_MORTGAGED -> "«$tile» в залоге — аренды нет"
                GameMessageKey.LANDED_FREE_PARKING -> "$a отдыхает на парковке"
                GameMessageKey.LANDED_JUST_VISITING -> "$a в гостях у тюрьмы"
                GameMessageKey.LANDED_GO -> "$a на клетке Старт!"
                GameMessageKey.CANNOT_AFFORD_BUY -> "Не хватает средств на «$tile» ($money)"
                GameMessageKey.DRAWN_CHANCE -> "$a открыл карту Шанс"
                GameMessageKey.DRAWN_CHEST -> "$a открыл карту Казны"
                GameMessageKey.NEEDS_FUNDS -> "$a: не хватает средств! Заложите активы или банкротство"
                GameMessageKey.PLAYER_BANKRUPT -> "$a объявлен банкротом!"
                GameMessageKey.PLAYER_WON -> "$a победил в партии!"
            }

            AppLanguage.EN -> when (banner.key) {
                GameMessageKey.READY_TO_SPIN -> "$a's turn — spin the slot!"
                GameMessageKey.SPINNING_REELS -> "$a pulls the lever..."
                GameMessageKey.ROLLED_SUM -> "$a spun $s steps"
                GameMessageKey.ROLLED_TRIPLE_EXTRA -> "$a: TRIPLE ($s steps)! Bonus spin!"
                GameMessageKey.PASSED_GO -> "$a passed GO: +$money"
                GameMessageKey.JAIL_FREED_BY_SLOT -> "$a broke out of Jail! Moving $s"
                GameMessageKey.JAIL_STILL_TRAPPED -> "$a stays in Jail"
                GameMessageKey.JAIL_AUTO_BAIL -> "$a paid $money bail and left Jail"
                GameMessageKey.JAIL_PAID_BAIL -> "$a paid $money to leave Jail"
                GameMessageKey.JAIL_USED_CARD -> "$a used a Get Out of Jail card"
                GameMessageKey.SENT_TO_JAIL -> "$a goes straight to Jail!"
                GameMessageKey.THREE_TRIPLES_JAIL -> "$a: 3 triples in a row — Jail!"
                GameMessageKey.BOUGHT_PROPERTY -> "$a bought $tile for $money"
                GameMessageKey.SKIPPED_PROPERTY -> "$a skipped $tile"
                GameMessageKey.PAID_RENT -> "$a paid $money rent to $t"
                GameMessageKey.PAID_TAX -> "$a paid $money tax"
                GameMessageKey.LANDED_OWN_PROPERTY -> "$a landed on own $tile"
                GameMessageKey.LANDED_MORTGAGED -> "$tile is mortgaged — no rent"
                GameMessageKey.LANDED_FREE_PARKING -> "$a rests at Free Parking"
                GameMessageKey.LANDED_JUST_VISITING -> "$a is just visiting Jail"
                GameMessageKey.LANDED_GO -> "$a landed on GO!"
                GameMessageKey.CANNOT_AFFORD_BUY -> "Not enough cash for $tile ($money)"
                GameMessageKey.DRAWN_CHANCE -> "$a drew a Chance card"
                GameMessageKey.DRAWN_CHEST -> "$a drew a Community Chest card"
                GameMessageKey.NEEDS_FUNDS -> "$a is in debt! Mortgage assets or declare bankruptcy"
                GameMessageKey.PLAYER_BANKRUPT -> "$a went bankrupt!"
                GameMessageKey.PLAYER_WON -> "$a wins the game!"
            }

            AppLanguage.ES -> when (banner.key) {
                GameMessageKey.READY_TO_SPIN -> "Turno de $a — ¡gira el slot!"
                GameMessageKey.SPINNING_REELS -> "$a gira los rodillos..."
                GameMessageKey.ROLLED_SUM -> "$a avanza $s casillas"
                GameMessageKey.ROLLED_TRIPLE_EXTRA -> "$a: ¡TRIPLE ($s)! ¡Turno extra!"
                GameMessageKey.PASSED_GO -> "$a pasó Salida: +$money"
                GameMessageKey.JAIL_FREED_BY_SLOT -> "¡$a salió de la cárcel! Avanza $s"
                GameMessageKey.JAIL_STILL_TRAPPED -> "$a sigue en la cárcel"
                GameMessageKey.JAIL_AUTO_BAIL -> "$a pagó fianza de $money"
                GameMessageKey.JAIL_PAID_BAIL -> "$a pagó $money para salir"
                GameMessageKey.JAIL_USED_CARD -> "$a usó tarjeta de libertad"
                GameMessageKey.SENT_TO_JAIL -> "¡$a va a la cárcel!"
                GameMessageKey.THREE_TRIPLES_JAIL -> "$a: 3 triples seguidos — ¡cárcel!"
                GameMessageKey.BOUGHT_PROPERTY -> "$a compró $tile por $money"
                GameMessageKey.SKIPPED_PROPERTY -> "$a pasó de $tile"
                GameMessageKey.PAID_RENT -> "$a pagó $money de alquiler a $t"
                GameMessageKey.PAID_TAX -> "$a pagó $money de impuesto"
                GameMessageKey.LANDED_OWN_PROPERTY -> "$a está en su propiedad $tile"
                GameMessageKey.LANDED_MORTGAGED -> "$tile está hipotecada — sin alquiler"
                GameMessageKey.LANDED_FREE_PARKING -> "$a descansa en Parking Libre"
                GameMessageKey.LANDED_JUST_VISITING -> "$a solo está de visita"
                GameMessageKey.LANDED_GO -> "¡$a cayó en Salida!"
                GameMessageKey.CANNOT_AFFORD_BUY -> "Sin fondos para $tile ($money)"
                GameMessageKey.DRAWN_CHANCE -> "$a sacó carta de Suerte"
                GameMessageKey.DRAWN_CHEST -> "$a sacó carta de Caja Común"
                GameMessageKey.NEEDS_FUNDS -> "$a tiene deuda. Hipoteca o bancarrota"
                GameMessageKey.PLAYER_BANKRUPT -> "¡$a está en bancarrota!"
                GameMessageKey.PLAYER_WON -> "¡$a ganó la partida!"
            }

            AppLanguage.DE -> when (banner.key) {
                GameMessageKey.READY_TO_SPIN -> "$a ist dran — dreh die Walzen!"
                GameMessageKey.SPINNING_REELS -> "$a zieht den Hebel..."
                GameMessageKey.ROLLED_SUM -> "$a zieht $s Felder"
                GameMessageKey.ROLLED_TRIPLE_EXTRA -> "$a: DRILLING ($s)! Extrazug!"
                GameMessageKey.PASSED_GO -> "$a über Los: +$money"
                GameMessageKey.JAIL_FREED_BY_SLOT -> "$a ist frei! Zieht $s Felder"
                GameMessageKey.JAIL_STILL_TRAPPED -> "$a bleibt im Gefängnis"
                GameMessageKey.JAIL_AUTO_BAIL -> "$a zahlte $money Kaution"
                GameMessageKey.JAIL_PAID_BAIL -> "$a zahlte $money für Freiheit"
                GameMessageKey.JAIL_USED_CARD -> "$a nutzte eine Freikarte"
                GameMessageKey.SENT_TO_JAIL -> "$a muss ins Gefängnis!"
                GameMessageKey.THREE_TRIPLES_JAIL -> "$a: 3 Drillinge — Gefängnis!"
                GameMessageKey.BOUGHT_PROPERTY -> "$a kaufte $tile für $money"
                GameMessageKey.SKIPPED_PROPERTY -> "$a übersprang $tile"
                GameMessageKey.PAID_RENT -> "$a zahlte $money Miete an $t"
                GameMessageKey.PAID_TAX -> "$a zahlte $money Steuer"
                GameMessageKey.LANDED_OWN_PROPERTY -> "$a auf eigener Straße $tile"
                GameMessageKey.LANDED_MORTGAGED -> "$tile belastet — keine Miete"
                GameMessageKey.LANDED_FREE_PARKING -> "$a auf Frei Parken"
                GameMessageKey.LANDED_JUST_VISITING -> "$a nur zu Besuch"
                GameMessageKey.LANDED_GO -> "$a landete auf Los!"
                GameMessageKey.CANNOT_AFFORD_BUY -> "Nicht genug Geld für $tile ($money)"
                GameMessageKey.DRAWN_CHANCE -> "$a zog eine Ereigniskarte"
                GameMessageKey.DRAWN_CHEST -> "$a zog eine Gemeinschaftskarte"
                GameMessageKey.NEEDS_FUNDS -> "$a im Minus! Belaste Besitz oder Insolvenz"
                GameMessageKey.PLAYER_BANKRUPT -> "$a ist insolvent!"
                GameMessageKey.PLAYER_WON -> "$a hat gewonnen!"
            }

            AppLanguage.FR -> when (banner.key) {
                GameMessageKey.READY_TO_SPIN -> "Tour de $a — lancez le slot !"
                GameMessageKey.SPINNING_REELS -> "$a lance les rouleaux..."
                GameMessageKey.ROLLED_SUM -> "$a avance de $s cases"
                GameMessageKey.ROLLED_TRIPLE_EXTRA -> "$a : TRIPLE ($s) ! Tour bonus !"
                GameMessageKey.PASSED_GO -> "$a passe Départ : +$money"
                GameMessageKey.JAIL_FREED_BY_SLOT -> "$a sort de prison ! Avance de $s"
                GameMessageKey.JAIL_STILL_TRAPPED -> "$a reste en prison"
                GameMessageKey.JAIL_AUTO_BAIL -> "$a paie $money de caution"
                GameMessageKey.JAIL_PAID_BAIL -> "$a paie $money pour sortir"
                GameMessageKey.JAIL_USED_CARD -> "$a utilise sa carte sortie"
                GameMessageKey.SENT_TO_JAIL -> "$a va en prison !"
                GameMessageKey.THREE_TRIPLES_JAIL -> "$a : 3 triples — en prison !"
                GameMessageKey.BOUGHT_PROPERTY -> "$a achète $tile pour $money"
                GameMessageKey.SKIPPED_PROPERTY -> "$a passe $tile"
                GameMessageKey.PAID_RENT -> "$a paie $money de loyer à $t"
                GameMessageKey.PAID_TAX -> "$a paie $money de taxe"
                GameMessageKey.LANDED_OWN_PROPERTY -> "$a est chez lui à $tile"
                GameMessageKey.LANDED_MORTGAGED -> "$tile hypothéqué — aucun loyer"
                GameMessageKey.LANDED_FREE_PARKING -> "$a se repose au Parc Gratuit"
                GameMessageKey.LANDED_JUST_VISITING -> "$a est en simple visite"
                GameMessageKey.LANDED_GO -> "$a arrive sur Départ !"
                GameMessageKey.CANNOT_AFFORD_BUY -> "Fonds insuffisants pour $tile ($money)"
                GameMessageKey.DRAWN_CHANCE -> "$a tire une carte Chance"
                GameMessageKey.DRAWN_CHEST -> "$a tire une Caisse de Communauté"
                GameMessageKey.NEEDS_FUNDS -> "$a est à découvert ! Hypothéquez ou faillite"
                GameMessageKey.PLAYER_BANKRUPT -> "$a fait faillite !"
                GameMessageKey.PLAYER_WON -> "$a remporte la partie !"
            }
        }
    }
}
