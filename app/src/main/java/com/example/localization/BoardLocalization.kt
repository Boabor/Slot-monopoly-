package com.example.localization

object BoardLocalization {

    private val ruTiles = listOf(
        "СТАРТ", "Житная ул.", "Казна", "Нагатинская", "Подоходный",
        "Рижская ж/д", "Варшавское ш.", "Шанс", "Огарёва ул.", "Парковая",
        "ТЮРЬМА", "Полянка", "Электросеть", "Сретенка", "Ростовская",
        "Курская ж/д", "Рязанский пр.", "Казна", "Вавилова ул.", "Рублёвское ш.",
        "ПАРКОВКА", "Тверская ул.", "Шанс", "Пушкинская", "Маяковского",
        "Казанская ж/д", "Грузинский вал", "Чайковского", "Водопровод", "Смоленская",
        "В ТЮРЬМУ", "Щусева ул.", "Гоголевский", "Казна", "Кутузовский",
        "Ленингр. ж/д", "Шанс", "Малая Бронная", "Налог роскоши", "Арбат"
    )

    private val enTiles = listOf(
        "GO", "Mediterranean", "Chest", "Baltic Ave", "Income Tax",
        "Reading RR", "Oriental Ave", "Chance", "Vermont Ave", "Connecticut",
        "JAIL", "St. Charles", "Electric Co.", "States Ave", "Virginia Ave",
        "Penn. RR", "St. James", "Chest", "Tennessee", "New York",
        "PARKING", "Kentucky", "Chance", "Indiana Ave", "Illinois Ave",
        "B. & O. RR", "Atlantic Ave", "Ventnor Ave", "Water Works", "Marvin Gdns",
        "GO TO JAIL", "Pacific Ave", "N. Carolina", "Chest", "Pennsylvania",
        "Short Line", "Chance", "Park Place", "Luxury Tax", "Boardwalk"
    )

    private val esTiles = listOf(
        "SALIDA", "Ronda Valencia", "Caja", "Lavapiés", "Impuesto",
        "Est. Goya", "Cuatro Caminos", "Suerte", "Reina Victoria", "Bravo Murillo",
        "CÁRCEL", "Glorieta Bilbao", "Electricidad", "Alberto Aguilera", "Fuencarral",
        "Est. Delicias", "Felipe II", "Caja", "Velázquez", "Serrano",
        "PARKING", "Av. América", "Suerte", "María Molina", "Cea Bermúdez",
        "Est. Mediodía", "Reyes Católicos", "Bailén", "Aguas", "Plaza España",
        "A LA CÁRCEL", "Puerta del Sol", "Alcalá", "Caja", "Gran Vía",
        "Est. Norte", "Suerte", "Castellana", "Imp. Lujo", "Paseo Prado"
    )

    private val deTiles = listOf(
        "LOS", "Badstraße", "Gemeinsch.", "Turmstraße", "Eink.Steuer",
        "Südbahnhof", "Chausseestr.", "Ereignis", "Elisenstraße", "Poststraße",
        "GEFÄNGNIS", "Seestraße", "E-Werk", "Hafenstraße", "Neue Straße",
        "Westbahnhof", "Münchner Str.", "Gemeinsch.", "Wiener Str.", "Berliner Str.",
        "FREI PARKEN", "Theaterstr.", "Ereignis", "Museumstraße", "Opernplatz",
        "Nordbahnhof", "Lessingstr.", "Schillerstr.", "Wasserwerk", "Goethestraße",
        "IN HAFT", "Rathausplatz", "Hauptstraße", "Gemeinsch.", "Bahnhofstr.",
        "Hauptbahnh.", "Ereignis", "Parkstraße", "Zusatzsteuer", "Schlossallee"
    )

    private val frTiles = listOf(
        "DÉPART", "Belleville", "Caisse", "Lecourbe", "Impôts",
        "Gare Montp.", "Vaugirard", "Chance", "Courcelles", "République",
        "PRISON", "La Villette", "Électricité", "Neuilly", "Paradis",
        "Gare Lyon", "Mozart", "Caisse", "Saint-Michel", "Pigalle",
        "PARC GRATUIT", "Matignon", "Chance", "Malesherbes", "Henri-Martin",
        "Gare Nord", "Saint-Honoré", "La Bourse", "Eaux", "La Fayette",
        "EN PRISON", "Breteuil", "Foch", "Caisse", "Capucines",
        "Gare St-Laz.", "Chance", "Champs-Élys.", "Taxe Luxe", "Rue de la Paix"
    )

    fun tileName(index: Int, lang: AppLanguage): String {
        val list = when (lang) {
            AppLanguage.RU -> ruTiles
            AppLanguage.EN -> enTiles
            AppLanguage.ES -> esTiles
            AppLanguage.DE -> deTiles
            AppLanguage.FR -> frTiles
        }
        return list.getOrElse(index) { "" }
    }

    fun shortTileName(index: Int, lang: AppLanguage): String {
        val full = tileName(index, lang)
        return if (full.length <= 10) full else full.take(9) + "."
    }

    fun cardDescription(cardId: Int, lang: AppLanguage): String {
        val c = lang.currency
        return when (lang) {
            AppLanguage.RU -> when (cardId) {
                0 -> "Отправляйтесь на СТАРТ и получите ${c}200!"
                1 -> "Прогулка по Арбату — перейдите на Арбат."
                2 -> "Перейдите на площадь Маяковского."
                3 -> "Перейдите на ул. Полянка."
                4 -> "Отойдите на 3 клетки назад."
                5 -> "Выигрыш по облигациям: получите ${c}150."
                6 -> "Дивиденды банка: получите ${c}50."
                7 -> "Штраф за превышение скорости: заплатите ${c}50."
                8 -> "Отправляйтесь прямо в Тюрьму!"
                9 -> "Бесплатный выход из тюрьмы! Сохраните карту."
                10 -> "Ремонт: заплатите ${c}25 за дом и ${c}100 за отель."
                100 -> "Перейдите на СТАРТ и получите ${c}200."
                101 -> "Банковская ошибка в вашу пользу: +${c}200!"
                102 -> "Вы получили наследство: +${c}100."
                103 -> "Продажа акций: получите ${c}50."
                104 -> "Консультационный гонорар: +${c}25."
                105 -> "Оплата счёта врача: заплатите ${c}50."
                106 -> "Оплата обучения: заплатите ${c}100."
                107 -> "Отправляйтесь прямо в Тюрьму!"
                108 -> "Карта освобождения из тюрьмы! Сохраните её."
                109 -> "Ваш день рождения! Каждый игрок дарит вам ${c}25."
                else -> ""
            }

            AppLanguage.EN -> when (cardId) {
                0 -> "Advance to GO and collect ${c}200!"
                1 -> "Take a walk on Boardwalk."
                2 -> "Advance to Illinois Ave."
                3 -> "Advance to St. Charles Place."
                4 -> "Go back 3 spaces."
                5 -> "Your building loan matures: collect ${c}150."
                6 -> "Bank pays you dividend of ${c}50."
                7 -> "Speeding fine: pay ${c}50."
                8 -> "Go directly to Jail!"
                9 -> "Get Out of Jail Free! Keep this card."
                10 -> "Repairs: pay ${c}25 per house and ${c}100 per hotel."
                100 -> "Advance to GO and collect ${c}200."
                101 -> "Bank error in your favor: collect ${c}200!"
                102 -> "You inherit ${c}100."
                103 -> "From sale of stock you get ${c}50."
                104 -> "Receive ${c}25 consultancy fee."
                105 -> "Doctor's fee: pay ${c}50."
                106 -> "School fees: pay ${c}100."
                107 -> "Go directly to Jail!"
                108 -> "Get Out of Jail Free! Keep this card."
                109 -> "It's your birthday! Collect ${c}25 from every player."
                else -> ""
            }

            AppLanguage.ES -> when (cardId) {
                0 -> "¡Avanza a SALIDA y cobra ${c}200!"
                1 -> "Ve al Paseo del Prado."
                2 -> "Avanza hasta Cea Bermúdez."
                3 -> "Avanza hasta Glorieta de Bilbao."
                4 -> "Retrocede 3 casillas."
                5 -> "Vence tu inversión: cobra ${c}150."
                6 -> "Dividendo bancario: cobra ${c}50."
                7 -> "Multa de tráfico: paga ${c}50."
                8 -> "¡Ve directo a la Cárcel!"
                9 -> "¡Sal gratis de la cárcel! Guarda esta tarjeta."
                10 -> "Reparaciones: paga ${c}25 por casa y ${c}100 por hotel."
                100 -> "Avanza a SALIDA y cobra ${c}200."
                101 -> "Error bancario a tu favor: +${c}200."
                102 -> "Recibes una herencia de ${c}100."
                103 -> "Venta de acciones: cobra ${c}50."
                104 -> "Honorarios de consultoría: +${c}25."
                105 -> "Factura médica: paga ${c}50."
                106 -> "Gastos escolares: paga ${c}100."
                107 -> "¡Ve directo a la Cárcel!"
                108 -> "¡Sal gratis de la cárcel! Guarda esta tarjeta."
                109 -> "¡Es tu cumpleaños! Cobra ${c}25 de cada jugador."
                else -> ""
            }

            AppLanguage.DE -> when (cardId) {
                0 -> "Rücke vor bis auf LOS und erhalte ${c}200!"
                1 -> "Rücke vor bis zur Schlossallee."
                2 -> "Rücke vor bis zum Opernplatz."
                3 -> "Rücke vor bis zur Seestraße."
                4 -> "Gehe 3 Felder zurück."
                5 -> "Bausparvertrag wird fällig: +${c}150."
                6 -> "Bank-Dividende: erhalte ${c}50."
                7 -> "Strafzettel: zahle ${c}50."
                8 -> "Gehe direkt ins Gefängnis!"
                9 -> "Du kommst aus dem Gefängnis frei! Behalte diese Karte."
                10 -> "Renovierung: zahle ${c}25 pro Haus und ${c}100 pro Hotel."
                100 -> "Rücke vor bis auf LOS und erhalte ${c}200."
                101 -> "Bank-Irrtum zu deinen Gunsten: +${c}200!"
                102 -> "Du erbst ${c}100."
                103 -> "Aus Lagerverkäufen erhältst du ${c}50."
                104 -> "Beratungshonorar: +${c}25."
                105 -> "Arztkosten: zahle ${c}50."
                106 -> "Schulgeld: zahle ${c}100."
                107 -> "Gehe direkt ins Gefängnis!"
                108 -> "Du kommst aus dem Gefängnis frei! Behalte diese Karte."
                109 -> "Du hast Geburtstag! Jeder Spieler schenkt dir ${c}25."
                else -> ""
            }

            AppLanguage.FR -> when (cardId) {
                0 -> "Avancez jusqu'à DÉPART et recevez ${c}200 !"
                1 -> "Rendez-vous Rue de la Paix."
                2 -> "Avancez jusqu'à Henri-Martin."
                3 -> "Avancez jusqu'à La Villette."
                4 -> "Reculez de 3 cases."
                5 -> "Votre immeuble rapporte : recevez ${c}150."
                6 -> "Dividende bancaire : recevez ${c}50."
                7 -> "Amende pour excès de vitesse : payez ${c}50."
                8 -> "Allez directement en Prison !"
                9 -> "Vous êtes libéré de prison ! Gardez cette carte."
                10 -> "Réparations : payez ${c}25 par maison et ${c}100 par hôtel."
                100 -> "Avancez jusqu'à DÉPART et recevez ${c}200."
                101 -> "Erreur de la banque en votre faveur : +${c}200 !"
                102 -> "Vous héritez de ${c}100."
                103 -> "La vente de votre stock rapporte ${c}50."
                104 -> "Honoraires de conseil : +${c}25."
                105 -> "Frais médicaux : payez ${c}50."
                106 -> "Frais de scolarité : payez ${c}100."
                107 -> "Allez directement en Prison !"
                108 -> "Vous êtes libéré de prison ! Gardez cette carte."
                109 -> "C'est votre anniversaire ! Chaque joueur vous donne ${c}25."
                else -> ""
            }
        }
    }
}
