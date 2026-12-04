package com.example.data

object DeadFrontierCatalog {

    val outposts: List<String> = listOf(
        "Nastya's Holdout",
        "Dogg's Stockade",
        "Precinct 13",
        "Fort Pastor",
        "Secronom Bunker",
        "Camp Valcrest"
    )

    val bosses: List<BossInfo> = listOf(
        BossInfo(
            id = "boss_mother",
            name = "Mother",
            tier = ZoneTier.YELLOW,
            hp = 2400,
            flamingHp = 4800,
            expReward = 12500,
            damageRange = "18 - 32",
            speedRating = "Lenta",
            aggroType = "Invoca arañas y corredores al recibir daño",
            spawnZones = listOf("Zona Amarilla", "Zona Naranja", "Alrededores de Dogg's Stockade"),
            lootHighlights = listOf("Armas Lv 40-70", "Munición 5.56mm / 12G", "Efectivo $15k-$45k"),
            bestWeapons = listOf("Grinder X3", "AA-12", "Street Dog 99"),
            strategy = "Mantén distancia media y limpia primero las crías/tendrils que genera. Su giro es lento, ideal para rodearla en círculos amplios sin quedar atrapado en callejones.",
            spawnHourlyChance = "Alta (2-3 por ciclo horario en Z. Amarilla/Naranja)"
        ),
        BossInfo(
            id = "boss_giant_spider",
            name = "Giant Spider",
            tier = ZoneTier.ORANGE,
            hp = 4200,
            flamingHp = 8400,
            expReward = 24000,
            damageRange = "28 - 46",
            speedRating = "Muy Rápida",
            aggroType = "Emboscada veloz + salto corto",
            spawnZones = listOf("Zona Naranja", "Zona Roja", "Precinct 13 Este"),
            lootHighlights = listOf("Armas Lv 75-100", "Armaduras tácticas", "Implantes básicos"),
            bestWeapons = listOf("AA-12", "Uziel 14mm", "Grim Reaper"),
            strategy = "Usa armas con alto knockback (escopeta o ametralladora pesada) para frenar su carga. Evita pelear cerca de autos destruidos donde pueda acorralarte.",
            spawnHourlyChance = "Media-Alta (1-2 por ciclo horario)"
        ),
        BossInfo(
            id = "boss_titan",
            name = "Titan",
            tier = ZoneTier.RED,
            hp = 8500,
            flamingHp = 17000,
            expReward = 48000,
            damageRange = "48 - 75",
            speedRating = "Media-Alta",
            aggroType = "Ataque de área al golpear el suelo",
            spawnZones = listOf("Zona Roja", "Fort Pastor Sur", "Borde de Zona Negra"),
            lootHighlights = listOf("Armas Lv 100-115", "Armaduras pesadas", "Munición .50 BMG / 14mm"),
            bestWeapons = listOf("Gau-19", "Scar 9000", "X-Dusk Launcher"),
            strategy = "El Titan tiene alcance largo en línea recta. Corre en diagonal al escuchar su rugido y aprovecha la pausa tras cada golpe para descargar ráfagas críticas.",
            spawnHourlyChance = "Alta (2 por ciclo en Z. Roja)"
        ),
        BossInfo(
            id = "boss_wraith",
            name = "Wraith",
            tier = ZoneTier.RED,
            hp = 6800,
            flamingHp = 13600,
            expReward = 58000,
            damageRange = "52 - 80",
            speedRating = "Extrema (Invisibilidad parcial)",
            aggroType = "Se vuelve translúcido al acechar",
            spawnZones = listOf("Zona Roja", "Zona Negra", "Secronom Norte"),
            lootHighlights = listOf("Armas Lv 110-120", "Cajas de munición élite", "Alto loot de mercado"),
            bestWeapons = listOf("Wraith Cannon", "Dawn Enforcer", "Bio Reactive"),
            strategy = "Observa la distorsión en el asfalto y el humo oscuro. No recargues quieto: usa sprints cortos en ángulo de 90° justo cuando reaparece.",
            spawnHourlyChance = "Media (1-2 por ciclo)"
        ),
        BossInfo(
            id = "boss_black_titan",
            name = "Black Titan",
            tier = ZoneTier.BLACK,
            hp = 18000,
            flamingHp = 36000,
            expReward = 115000,
            damageRange = "78 - 115",
            speedRating = "Rápida",
            aggroType = "Resistencia alta al knockback + atrae horda",
            spawnZones = listOf("End Zone (SE)", "Secronom Bunker Sur", "Hospitales de Z. Negra"),
            lootHighlights = listOf("Gear Lv 120 Mastercrafted", "Implantes raros", "Componentes de evento"),
            bestWeapons = listOf("Wraith Cannon", "Gau-19", "Immolator"),
            strategy = "Prioriza escuadrón o gran movilidad (+35% sprint). Despeja la calle con explosivos antes de iniciar el kiteo en bloques de 4 esquinas.",
            spawnHourlyChance = "Frecuente (2-3 por ciclo en End Zone)"
        ),
        BossInfo(
            id = "boss_charred_titan",
            name = "Charred Titan",
            tier = ZoneTier.BLACK,
            hp = 26000,
            flamingHp = 48000,
            expReward = 165000,
            damageRange = "95 - 140",
            speedRating = "Muy Rápida",
            aggroType = "Emite llamas y genera vómito explosivo cercano",
            spawnZones = listOf("End Zone Profunda", "Death Row"),
            lootHighlights = listOf("Drops Lv 120+", "Efectivo alto", "Cajas de jefe"),
            bestWeapons = listOf("Wraith Cannon", "Immolator", "X-Dusk Launcher"),
            strategy = "Lleva armadura reparada al 100% y mínimo 4 kits médicos pesados. Nunca lo enfrentes dentro de interiores estrechos.",
            spawnHourlyChance = "Baja-Media (1 por ciclo en EZ/DR)"
        ),
        BossInfo(
            id = "boss_devil_hound",
            name = "Devil Hound",
            tier = ZoneTier.WASTELAND,
            hp = 22000,
            flamingHp = 42000,
            expReward = 180000,
            damageRange = "105 - 150",
            speedRating = "Letal",
            aggroType = "Persecución implacable con salto veloz",
            spawnZones = listOf("Wastelands", "Camp Valcrest Exterior"),
            lootHighlights = listOf("Planos de crafteo", "Armas Wasteland", "Implantes de velocidad"),
            bestWeapons = listOf("Bio Reactive", "Wraith Cannon", "Dawn Enforcer"),
            strategy = "Se requieren implantes de agilidad/velocidad y armas de fuego sostenido con stunlock. Usa cercas o vehículos largos para romper su línea de salto.",
            spawnHourlyChance = "Media en Wastelands (1-2 por ciclo)"
        ),
        BossInfo(
            id = "boss_flaming_brawler",
            name = "Brawler",
            tier = ZoneTier.WASTELAND,
            hp = 34000,
            flamingHp = 64000,
            expReward = 240000,
            damageRange = "125 - 180",
            speedRating = "Rápida",
            aggroType = "Ondas de choque y resistencia extrema",
            spawnZones = listOf("Wastelands Profundas", "Raven Ridge"),
            lootHighlights = listOf("Loot endgame Lv 120-130", "Rare Scrap", "Implantes de daño"),
            bestWeapons = listOf("Immolator", "Wraith Cannon", "Gau-19"),
            strategy = "Ideal en grupo de 3+ jugadores. Uno atrae el aggro rotando en el perímetro mientras el resto mantiene fuego continuo sobre su espalda.",
            spawnHourlyChance = "Especial (1 por ciclo en Raven Ridge)"
        )
    )

    val weapons: List<WeaponInfo> = listOf(
        WeaponInfo(
            id = "wpn_wraith_cannon",
            name = "Wraith Cannon",
            weaponClass = WeaponClass.MG,
            proficiencyReq = 120,
            dps = 1140,
            dph = 57.0,
            critChance = "Muy Alta (40%)",
            attacksPerSec = 20.0,
            knockback = "Alto",
            aggroNoise = "Muy Alto",
            ammoType = "12.7mm / Pesada",
            baselinePrice = 42000000L,
            bestFor = "Jefes de Zona Negra, Outpost Attacks y Wastelands",
            notes = "Una de las opciones más balanceadas para derretir Black Titans y sostener oleadas masivas."
        ),
        WeaponInfo(
            id = "wpn_gau_19",
            name = "GAU-19",
            weaponClass = WeaponClass.MG,
            proficiencyReq = 120,
            dps = 920,
            dph = 38.5,
            critChance = "Media (22%)",
            attacksPerSec = 24.0,
            knockback = "Muy Alto",
            aggroNoise = "Extremo",
            ammoType = "12.7mm Rifle",
            baselinePrice = 16500000L,
            bestFor = "Control de masas y farming de EXP en SE",
            notes = "Excelente relación costo-beneficio para grinding continuo en Secronom Bunker."
        ),
        WeaponInfo(
            id = "wpn_immolator",
            name = "Immolator",
            weaponClass = WeaponClass.EXPLOSIVE,
            proficiencyReq = 120,
            dps = 1280,
            dph = 320.0,
            critChance = "Nula (Área)",
            attacksPerSec = 4.0,
            knockback = "Masivo",
            aggroNoise = "Extremo",
            ammoType = "Granadas / Combustible",
            baselinePrice = 68000000L,
            bestFor = "Limpieza rápida de hordas y eventos Doble EXP",
            notes = "Genera aggro instantáneo en toda la manzana; vigila tu posición para evitar autodaño."
        ),
        WeaponInfo(
            id = "wpn_scar_9000",
            name = "SCAR 9000",
            weaponClass = WeaponClass.RIFLE,
            proficiencyReq = 110,
            dps = 510,
            dph = 255.0,
            critChance = "Extrema (80%)",
            attacksPerSec = 2.0,
            knockback = "Medio",
            aggroNoise = "Moderado",
            ammoType = "12.7mm Rifle",
            baselinePrice = 5400000L,
            bestFor = "Looting seguro y eliminación precisa de jefes",
            notes = "Disparo perforante ideal para jugadores enfocados en críticos y bajo gasto de munición."
        ),
        WeaponInfo(
            id = "wpn_dawn_enforcer",
            name = "Dawn Enforcer",
            weaponClass = WeaponClass.PISTOL,
            proficiencyReq = 120,
            dps = 680,
            dph = 170.0,
            critChance = "Extrema (80%)",
            attacksPerSec = 4.0,
            knockback = "Medio-Alto",
            aggroNoise = "Bajo-Moderado",
            ammoType = ".50 AE",
            baselinePrice = 29000000L,
            bestFor = "Looting en Death Row y cacería silenciosa",
            notes = "Permite moverte rápido y mantener el aggro bajo mientras limpias edificios infestados."
        ),
        WeaponInfo(
            id = "wpn_bio_reactive",
            name = "Bio Reactive",
            weaponClass = WeaponClass.SHOTGUN,
            proficiencyReq = 120,
            dps = 980,
            dph = 245.0,
            critChance = "Alta (55%)",
            attacksPerSec = 4.0,
            knockback = "Muy Alto",
            aggroNoise = "Alto",
            ammoType = "10 Gauge",
            baselinePrice = 49000000L,
            bestFor = "Wraith, Devil Hound y defensa de pasillos",
            notes = "Cono amplio con tremendo stunlock a quemarropa."
        ),
        WeaponInfo(
            id = "wpn_aa12",
            name = "AA-12",
            weaponClass = WeaponClass.SHOTGUN,
            proficiencyReq = 100,
            dps = 590,
            dph = 147.5,
            critChance = "Media (35%)",
            attacksPerSec = 4.0,
            knockback = "Alto",
            aggroNoise = "Alto",
            ammoType = "12 Gauge",
            baselinePrice = 1850000L,
            bestFor = "Transición a Zona Roja y Fort Pastor",
            notes = "Muy económica en el mercado y confiable contra Giant Spiders."
        ),
        WeaponInfo(
            id = "wpn_uziel_14mm",
            name = "Uziel 14mm",
            weaponClass = WeaponClass.SMG,
            proficiencyReq = 110,
            dps = 710,
            dph = 44.3,
            critChance = "Media (30%)",
            attacksPerSec = 16.0,
            knockback = "Medio-Alto",
            aggroNoise = "Alto",
            ammoType = "14mm",
            baselinePrice = 8900000L,
            bestFor = "Grinding ágil y PvP / Outpost Attack",
            notes = "Cadencia veloz con recarga ágil para kitear sin perder ritmo."
        ),
        WeaponInfo(
            id = "wpn_xdusk_launcher",
            name = "X-Dusk Launcher",
            weaponClass = WeaponClass.EXPLOSIVE,
            proficiencyReq = 120,
            dps = 840,
            dph = 280.0,
            critChance = "Nula (Área)",
            attacksPerSec = 3.0,
            knockback = "Masivo",
            aggroNoise = "Extremo",
            ammoType = "Heavy Grenades",
            baselinePrice = 14200000L,
            bestFor = "Subir nivel rápido en End Zone",
            notes = "Excelente arma secundaria para despejar aglomeraciones antes de lootear."
        ),
        WeaponInfo(
            id = "wpn_street_dog_99",
            name = "Street Dog 99",
            weaponClass = WeaponClass.MG,
            proficiencyReq = 100,
            dps = 610,
            dph = 30.5,
            critChance = "Baja (18%)",
            attacksPerSec = 20.0,
            knockback = "Medio",
            aggroNoise = "Alto",
            ammoType = "5.56mm",
            baselinePrice = 3200000L,
            bestFor = "Grinding económico Lv 50-100",
            notes = "Munición barata y abundante en todo Fairview."
        ),
        WeaponInfo(
            id = "wpn_grim_reaper",
            name = "Grim Reaper",
            weaponClass = WeaponClass.CHAINSAW,
            proficiencyReq = 110,
            dps = 760,
            dph = 38.0,
            critChance = "Alta (50%)",
            attacksPerSec = 20.0,
            knockback = "Medio (Continuo)",
            aggroNoise = "Bajo",
            ammoType = "Sin munición",
            baselinePrice = 11500000L,
            bestFor = "Looting sin gastar dinero en balas",
            notes = "Despedaza infectados individuales en interiores manteniendo el ruido bajo."
        ),
        WeaponInfo(
            id = "wpn_tatakau",
            name = "Tatakau",
            weaponClass = WeaponClass.MELEE,
            proficiencyReq = 120,
            dps = 480,
            dph = 192.0,
            critChance = "Extrema (80%)",
            attacksPerSec = 2.5,
            knockback = "Bajo-Medio",
            aggroNoise = "Silencioso",
            ammoType = "Sin munición",
            baselinePrice = 7400000L,
            bestFor = "Looting sigiloso profesional",
            notes = "Permite saquear zonas rojas y negras con riesgo mínimo de disparar hordas."
        ),
        WeaponInfo(
            id = "wpn_grinder_x3",
            name = "Grinder X3",
            weaponClass = WeaponClass.CHAINSAW,
            proficiencyReq = 90,
            dps = 490,
            dph = 24.5,
            critChance = "Media (35%)",
            attacksPerSec = 20.0,
            knockback = "Bajo-Medio",
            aggroNoise = "Bajo",
            ammoType = "Sin munición",
            baselinePrice = 1950000L,
            bestFor = "Jugadores intermedios y misiones de limpieza",
            notes = "Fácil de dominar y muy rentable para ahorrar millones al inicio."
        )
    )

    val locations: List<LocationInfo> = listOf(
        LocationInfo(
            id = "loc_nastyas",
            name = "Nastya's Holdout",
            isOutpost = true,
            tier = ZoneTier.GREEN,
            gridX = 3,
            gridY = 3,
            recommendedLevel = "Lv 1 - 20",
            lootTier = "Básico (Tier 1)",
            services = listOf("Mercado", "Banco", "Almacén", "Patio", "Misiones"),
            commonBosses = listOf("Sin jefes directos"),
            description = "Primer refugio seguro al noroeste de Fairview. Ideal para aprender movimiento, misiones iniciales y acumular efectivo.",
            tacticalRoute = "Sal 2 bloques al Este para misiones rápidas de comida y medicina."
        ),
        LocationInfo(
            id = "loc_doggs",
            name = "Dogg's Stockade",
            isOutpost = true,
            tier = ZoneTier.YELLOW,
            gridX = 6,
            gridY = 5,
            recommendedLevel = "Lv 15 - 40",
            lootTier = "Intermedio (Tier 2)",
            services = listOf("Mercado", "Banco", "Almacén", "Misiones", "Doctor"),
            commonBosses = listOf("Mother"),
            description = "Fuerte de madera y contenedores en zona amarilla. Buen punto de comercio para munición ligera y armas de nivel medio.",
            tacticalRoute = "Sigue la avenida Sur-Este hacia Precinct 13 evitando callejones cerrados."
        ),
        LocationInfo(
            id = "loc_precinct13",
            name = "Precinct 13",
            isOutpost = true,
            tier = ZoneTier.ORANGE,
            gridX = 9,
            gridY = 7,
            recommendedLevel = "Lv 35 - 70",
            lootTier = "Avanzado (Tier 3)",
            services = listOf("Mercado", "Banco", "Almacén", "Misiones", "Ingeniero"),
            commonBosses = listOf("Mother", "Giant Spider"),
            description = "Antigua comisaría fortificada en el corazón naranja de Fairview. Excelente equilibrio entre riesgo y ganancia de EXP.",
            tacticalRoute = "Los edificios policiales al Norte dan buena munición .308 y 12G."
        ),
        LocationInfo(
            id = "loc_fort_pastor",
            name = "Fort Pastor",
            isOutpost = true,
            tier = ZoneTier.RED,
            gridX = 12,
            gridY = 9,
            recommendedLevel = "Lv 60 - 110",
            lootTier = "Alto (Tier 4)",
            services = listOf("Mercado", "Banco", "Almacén", "Misiones", "Servicios completos"),
            commonBosses = listOf("Titan", "Wraith", "Giant Spider"),
            description = "Iglesia y plaza fuertemente barricada en Zona Roja. Punto de partida favorito para cacerías rápidas de Titanes.",
            tacticalRoute = "Ruta recomendada a Secronom: 3E -> 2S pegado a la acera amplia."
        ),
        LocationInfo(
            id = "loc_secronom",
            name = "Secronom Bunker",
            isOutpost = true,
            tier = ZoneTier.BLACK,
            gridX = 15,
            gridY = 12,
            recommendedLevel = "Lv 100 - 325",
            lootTier = "Élite End Zone (Tier 5)",
            services = listOf("Mercado Global Activo", "Banco", "Almacén", "Clan", "Misiones Élite"),
            commonBosses = listOf("Black Titan", "Flaming Black Titan", "Wraith", "Charred Titan"),
            description = "El búnker militar principal de Fairview en el borde de la Zona Negra. Mayor liquidez de mercado y mejores recompensas de Outpost Attack.",
            tacticalRoute = "Para boss hunting horario, barre el cuadrante SE en espiral de 2x2 bloques."
        ),
        LocationInfo(
            id = "loc_valcrest",
            name = "Camp Valcrest",
            isOutpost = true,
            tier = ZoneTier.WASTELAND,
            gridX = 18,
            gridY = 14,
            recommendedLevel = "Lv 220 - 415",
            lootTier = "Endgame / Wasteland (Tier 6)",
            services = listOf("Mercado", "Banco", "Almacén", "Misiones Extremas"),
            commonBosses = listOf("Devil Hound", "Brawler", "Charred Titan"),
            description = "Campamento avanzado junto a las Wastelands y Raven Ridge. Solo para builds con alta velocidad y equipo Lv 120+.",
            tacticalRoute = "Cruza en escuadrón con implantes de agilidad y munición extra de reserva."
        ),
        LocationInfo(
            id = "loc_death_row",
            name = "Death Row (Hospital NE)",
            isOutpost = false,
            tier = ZoneTier.BLACK,
            gridX = 17,
            gridY = 9,
            recommendedLevel = "Lv 120+",
            lootTier = "Élite Médico / Armas",
            services = listOf("Sin zona segura - Solo looting"),
            commonBosses = listOf("Charred Titan", "Flaming Wraith"),
            description = "Complejo de alto riesgo infestado de mutantes rápidos. Excelente tasa de loot de armas y kits médicos avanzados.",
            tacticalRoute = "Usa arma silenciosa dentro de edificios y ten explosivo en el slot 3."
        ),
        LocationInfo(
            id = "loc_raven_ridge",
            name = "Raven Ridge",
            isOutpost = false,
            tier = ZoneTier.WASTELAND,
            gridX = 19,
            gridY = 6,
            recommendedLevel = "Lv 275+",
            lootTier = "Endgame Máximo",
            services = listOf("Sin zona segura - Zona extrema"),
            commonBosses = listOf("Brawler", "Devil Hound"),
            description = "Región montañosa aislada con la mayor concentración de EXP por hora para veteranos.",
            tacticalRoute = "Nunca entres sin boosts de velocidad y armadura recién reparada."
        )
    )

    val hourlyBossPools: List<HourlyBossPoolEntry> = listOf(
        HourlyBossPoolEntry(
            zoneTier = ZoneTier.YELLOW,
            regionName = "Anillo Amarillo (Dogg's)",
            cycleSlots = "2-3 spawns / hora",
            typicalBosses = listOf("Mother", "Flaming Mother"),
            flamingOdds = "~15%"
        ),
        HourlyBossPoolEntry(
            zoneTier = ZoneTier.ORANGE,
            regionName = "Centro Naranja (Precinct 13)",
            cycleSlots = "2-3 spawns / hora",
            typicalBosses = listOf("Giant Spider", "Mother"),
            flamingOdds = "~25%"
        ),
        HourlyBossPoolEntry(
            zoneTier = ZoneTier.RED,
            regionName = "Sector Rojo (Fort Pastor)",
            cycleSlots = "3-4 spawns / hora",
            typicalBosses = listOf("Titan", "Wraith", "Giant Spider"),
            flamingOdds = "~35%"
        ),
        HourlyBossPoolEntry(
            zoneTier = ZoneTier.BLACK,
            regionName = "End Zone SE (Secronom)",
            cycleSlots = "4-5 spawns / hora",
            typicalBosses = listOf("Black Titan", "Wraith", "Charred Titan"),
            flamingOdds = "~45%"
        ),
        HourlyBossPoolEntry(
            zoneTier = ZoneTier.WASTELAND,
            regionName = "Wastelands & Raven Ridge",
            cycleSlots = "2-3 spawns / hora",
            typicalBosses = listOf("Devil Hound", "Brawler", "Charred Titan"),
            flamingOdds = "~55%"
        )
    )

    val missionGuides: List<MissionGuide> = listOf(
        MissionGuide(
            id = "mis_dr_black",
            title = "Investigación del Dr. Black",
            outpost = "Secronom Bunker",
            difficulty = "Difícil",
            rewardExp = "+85,000 EXP",
            rewardCash = "$120,000",
            recommendedGear = "Arma silenciosa + MG/Explosivo + 3 medkits pesados",
            steps = listOf(
                "Acepta la misión en el tablero de Secronom Bunker y repara tu armadura al 100%.",
                "Dirígete al hospital marcado (3 bloques al Este, 2 al Sur) pegado a los bordes de la calle.",
                "Limpia el vestíbulo con arma melee o pistola crítica para no despertar horda exterior.",
                "Revisa las camillas y escritorios brillando en el ala norte hasta recoger las 3 muestras.",
                "Sal corriendo en diagonal evitando el respawn de calle y entrega al Dr. Black en el búnker."
            ),
            proTip = "Si aparece un ciclo horario nuevo mientras estás dentro, revisa el BossMap antes de salir a la calle."
        ),
        MissionGuide(
            id = "mis_secronom_exterm",
            title = "Exterminio en el Sector SE",
            outpost = "Secronom Bunker",
            difficulty = "Extrema",
            rewardExp = "+140,000 EXP",
            rewardCash = "$185,000",
            recommendedGear = "GAU-19 / Wraith Cannon + 4,000 balas + implantes de sprint",
            steps = listOf(
                "Equipa comida y boost de hambre en 'Nourished' (+EXP y regeneración).",
                "Coordina un grupo de 2-3 jugadores en el canal #misiones del chat global.",
                "Llega al bloque objetivo y realiza un disparo al aire para agrupar la oleada.",
                "Mantén un patrón de kiteo en '8' alrededor de la intersección central.",
                "Prioriza eliminar vómitos explosivos y corredores antes de rematar a los Titanes."
            ),
            proTip = "Completa esta misión justo antes de un Outpost Attack para encadenar más de 300k EXP en 20 minutos."
        ),
        MissionGuide(
            id = "mis_fort_pastor_rescue",
            title = "Extracción en Fort Pastor",
            outpost = "Fort Pastor",
            difficulty = "Media-Alta",
            rewardExp = "+45,000 EXP",
            rewardCash = "$62,000",
            recommendedGear = "AA-12 / SCAR 9000 + 2 medkits",
            steps = listOf(
                "Verifica que llevas al menos 4 espacios libres en tu inventario antes de salir.",
                "Avanza 2 bloques al Oeste desde Fort Pastor esquivando autos en llamas.",
                "Localiza la señal de radio en el segundo edificio de oficinas.",
                "Defiende la puerta principal 45 segundos usando knockback de escopeta.",
                "Regresa a Fort Pastor por la avenida norte (menos spawns cerrados)."
            ),
            proTip = "Es una de las misiones más rentables por minuto entre nivel 55 y 95."
        ),
        MissionGuide(
            id = "mis_wasteland_relay",
            title = "Antena de las Wastelands",
            outpost = "Camp Valcrest",
            difficulty = "Muy Extrema",
            rewardExp = "+260,000 EXP",
            rewardCash = "$310,000",
            recommendedGear = "Bio Reactive / Immolator + Armadura Lv 120 GC + Boost Velocidad",
            steps = listOf(
                "Activa implantes de velocidad/agilidad y lleva medicina de curación instantánea.",
                "Cruza el perímetro este de Camp Valcrest evitando atraer dos Devil Hounds a la vez.",
                "Activa la primera caja de energía y aléjate inmediatamente del pico de aggro.",
                "Completa el segundo y tercer nodo rodeando la valla metálica en sentido horario.",
                "Regresa al campamento en sprint controlado guardando 30% de energía para emergencias."
            ),
            proTip = "Nunca dejes tu barra de sprint en 0%: detén el sprint 1 segundo antes para recuperar rápido."
        )
    )

    val levelingRoadmap: List<LevelingTier> = listOf(
        LevelingTier(
            range = "Lv 1 - 35",
            outpost = "Nastya's -> Dogg's Stockade",
            focus = "Misiones diarias + Outpost Attacks",
            recommendedBuild = "Melee/Pistola + Agilidad a 75 rápido",
            hourlyExpTarget = "40k - 120k EXP/h",
            tips = listOf(
                "Mantén el estado 'Nourished' (verde) para no perder bonificación de EXP.",
                "Sube Agilidad primero para esquivar corredores sin gastar en reparaciones.",
                "Vende el loot en el mercado en vez de reciclar objetos con stats altos."
            )
        ),
        LevelingTier(
            range = "Lv 35 - 75",
            outpost = "Precinct 13 -> Fort Pastor",
            focus = "Grinding en intersecciones + Jefes Naranja",
            recommendedBuild = "AA-12 o Street Dog 99 + Critical Hit 80+",
            hourlyExpTarget = "180k - 450k EXP/h",
            tips = listOf(
                "Caza Mothers y Giant Spiders cada hora usando el BossMap.",
                "No faltes a ningún Outpost Attack: multiplican tu EXP por minuto."
            )
        ),
        LevelingTier(
            range = "Lv 75 - 150",
            outpost = "Secronom Bunker (EZ)",
            focus = "Ciclos de BossMap + Hordas en SE",
            recommendedBuild = "GAU-19 + X-Dusk Launcher + Armadura Lv 100-120",
            hourlyExpTarget = "750k - 1.8M EXP/h",
            tips = listOf(
                "Haz todas las misiones diarias de Secronom Bunker cada día.",
                "Alterna entre looting sigiloso (para financiar balas) y sesiones intensas de grinding."
            )
        ),
        LevelingTier(
            range = "Lv 150 - 325",
            outpost = "Secronom Bunker / Death Row",
            focus = "Flaming Black Titans + Eventos Doble EXP",
            recommendedBuild = "Wraith Cannon + Bio Reactive + Implantes EXP/Velocidad",
            hourlyExpTarget = "2.2M - 5.5M EXP/h",
            tips = listOf(
                "Ahorra tus boosts de EXP para fines de semana de evento especial.",
                "Invierte en equipo Godcrafted (GC) cuando los precios bajen en el mercado."
            )
        ),
        LevelingTier(
            range = "Lv 325 - 415",
            outpost = "Camp Valcrest / Raven Ridge",
            focus = "Wasteland Bosses + Top Survivor semanal",
            recommendedBuild = "Immolator + Wraith Cannon + Set completo de implantes endgame",
            hourlyExpTarget = "6M - 14M+ EXP/h",
            tips = listOf(
                "Juega en escuadrón fijo para limpiar ciclos horarios de Raven Ridge sin bajas.",
                "Controla el mercado de munición pesada antes del reset semanal."
            )
        )
    )

    val tacticalTips: List<TacticalTip> = listOf(
        TacticalTip(
            id = "tip_aggro",
            category = "Combate",
            title = "Control de Aggro por Ruido",
            detail = "Los explosivos y ametralladoras disparan el aggro al máximo en segundos. Usa melee o pistola crítica al entrar a edificios y reserva el arma pesada para despejar la salida."
        ),
        TacticalTip(
            id = "tip_kiting",
            category = "Movimiento",
            title = "Kiteo en Ochos y Esquinas",
            detail = "Nunca corras en línea recta hacia zonas sin explorar. Rodea intersecciones abiertas en forma de '8' para agrupar zombis y maximizar el daño perforante o explosivo."
        ),
        TacticalTip(
            id = "tip_cycle",
            category = "BossMap",
            title = "Aprovecha el Reset :00 UTC",
            detail = "Los jefes de Fairview se regeneran cada hora exacta (XX:00 UTC). Sal 2 minutos después del reset y revisa los reportes del BossMap para cazar 3-4 jefes seguidos."
        ),
        TacticalTip(
            id = "tip_market",
            category = "Economía",
            title = "Compra en Fin de Semana, Vende en OA",
            detail = "Durante eventos de loot el precio de armas y armaduras suele bajar; la munición pesada y medkits suben durante ataques intensos a outposts y carreras de Top Survivor."
        ),
        TacticalTip(
            id = "tip_armour",
            category = "Supervivencia",
            title = "Repara tu Armadura al 60%",
            detail = "Una armadura rota te deja expuesto a morir de 2 golpes de un Black Titan. Lleva siempre una segunda armadura de respaldo en expediciones largas."
        )
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "ach_first_login",
            title = "Primer Día en Fairview",
            description = "Conecta tu cuenta táctica y activa la sincronización en la nube.",
            category = "General",
            target = 1,
            xpReward = 100,
            autoTriggerHint = "Se desbloquea automáticamente al iniciar sesión."
        ),
        AchievementDef(
            id = "ach_boss_scout",
            title = "Informante del BossMap",
            description = "Reporta un avistamiento de jefe en el ciclo horario actual.",
            category = "BossMap",
            target = 1,
            xpReward = 200,
            autoTriggerHint = "Toca una celda en BossMap y reporta un jefe."
        ),
        AchievementDef(
            id = "ach_boss_veteran",
            title = "Rastreador de Titanes",
            description = "Reporta 5 jefes en el BossMap horario para ayudar a la comunidad.",
            category = "BossMap",
            target = 5,
            xpReward = 450,
            autoTriggerHint = "Reporta 5 avistamientos en BossMap."
        ),
        AchievementDef(
            id = "ach_damage_analyst",
            title = "Analista Balístico",
            description = "Compara estadísticas de daño de al menos 2 armas en el comparador.",
            category = "Arsenal",
            target = 1,
            xpReward = 150,
            autoTriggerHint = "Usa el comparador de daño en Mercado."
        ),
        AchievementDef(
            id = "ach_market_broker",
            title = "Corredor de Secronom",
            description = "Publica un reporte de precio real en el mercado en vivo.",
            category = "Mercado",
            target = 1,
            xpReward = 200,
            autoTriggerHint = "Presiona 'Reportar precio' en la pestaña Mercado."
        ),
        AchievementDef(
            id = "ach_market_tycoon",
            title = "Magnate de Fairview",
            description = "Registra 5 reportes de precios en distintos outposts.",
            category = "Mercado",
            target = 5,
            xpReward = 500,
            autoTriggerHint = "Aporta 5 reportes de precios."
        ),
        AchievementDef(
            id = "ach_global_voice",
            title = "Voz de la Radio",
            description = "Envía tu primer mensaje en el chat global integrado.",
            category = "Comunidad",
            target = 1,
            xpReward = 150,
            autoTriggerHint = "Escribe un mensaje en Comunidad > Chat Global."
        ),
        AchievementDef(
            id = "ach_sentinel",
            title = "Centinela de Alerta",
            description = "Publica una alerta de evento, jefe o ataque de outpost.",
            category = "Comunidad",
            target = 1,
            xpReward = 250,
            autoTriggerHint = "Crea una alerta en Comunidad > Alertas."
        ),
        AchievementDef(
            id = "ach_mission_ready",
            title = "Veterano de Misiones",
            description = "Completa todos los pasos de una guía de misión difícil.",
            category = "Táctica",
            target = 1,
            xpReward = 300,
            autoTriggerHint = "Marca todos los pasos de una misión en Guía > Táctica."
        ),
        AchievementDef(
            id = "ach_profile_linked",
            title = "Identidad Verificada",
            description = "Registra o busca una ficha de personaje por nombre.",
            category = "Perfil",
            target = 1,
            xpReward = 200,
            autoTriggerHint = "Registra tu personaje o busca uno en Perfil."
        ),
        AchievementDef(
            id = "ach_black_titan_slayer",
            title = "Cazador de Black Titan",
            description = "Hito personal: derrota a tu primer Black Titan en End Zone.",
            category = "Hito In-Game",
            target = 1,
            xpReward = 400,
            autoTriggerHint = "Puedes reclamarlo manualmente al lograrlo en el juego."
        ),
        AchievementDef(
            id = "ach_wasteland_survivor",
            title = "Sobreviviente de Wastelands",
            description = "Hito personal: llega vivo a Camp Valcrest desde Secronom Bunker.",
            category = "Hito In-Game",
            target = 1,
            xpReward = 500,
            autoTriggerHint = "Puedes reclamarlo manualmente al lograrlo en el juego."
        )
    )

    fun formatDfCash(amount: Long): String {
        return when {
            amount >= 1_000_000_000L -> String.format("%.2fB", amount / 1_000_000_000.0)
            amount >= 1_000_000L -> String.format("%.2fM", amount / 1_000_000.0)
            amount >= 1_000L -> String.format("%,d", amount)
            else -> amount.toString()
        }
    }

    fun zoneTierForGrid(x: Int, y: Int): ZoneTier {
        val dist = x + y
        return when {
            x >= 18 || (x >= 17 && y >= 13) -> ZoneTier.WASTELAND
            dist >= 24 -> ZoneTier.BLACK
            dist >= 18 -> ZoneTier.RED
            dist >= 13 -> ZoneTier.ORANGE
            dist >= 8 -> ZoneTier.YELLOW
            else -> ZoneTier.GREEN
        }
    }

    fun nearestOutpostForGrid(x: Int, y: Int): LocationInfo {
        val outpostLocs = locations.filter { it.isOutpost }
        return outpostLocs.minBy { loc ->
            val dx = loc.gridX - x
            val dy = loc.gridY - y
            dx * dx + dy * dy
        }
    }

    fun relativeDirections(from: LocationInfo, toX: Int, toY: Int): String {
        val dx = toX - from.gridX
        val dy = toY - from.gridY
        val parts = mutableListOf<String>()
        if (dx > 0) parts.add("${dx}E")
        if (dx < 0) parts.add("${-dx}O")
        if (dy > 0) parts.add("${dy}S")
        if (dy < 0) parts.add("${-dy}N")
        val vector = if (parts.isEmpty()) "En el perímetro" else parts.joinToString(" ")
        return "$vector desde ${from.name.substringBefore(" ")}"
    }
}
