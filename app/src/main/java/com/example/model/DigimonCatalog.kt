package com.example.model

import com.example.data.local.LocalPartner

object DigimonCatalog {

    val allSpecies: List<DigimonSpecies> = listOf(
        // ==================== FRESH (BABY I) ====================
        DigimonSpecies(
            id = "botamon",
            name = "Botamon",
            stage = DigimonStage.FRESH,
            attribute = DigimonAttribute.FREE,
            type = "Slime",
            bio = "A newly hatched Digital Monster covered in soft, pitch-black fuzz. Too small to fight directly, it blows sizzling acid bubbles to startle predators while absorbing data from warm meals.",
            signatureMove = "Acid Bubble",
            signatureMoveDesc = "Spits a volley of bubbling acidic foam to buy time to escape.",
            baseStrength = 10,
            baseAgility = 9,
            baseDefense = 8,
            primaryHex = 0xFF2D313A,
            accentHex = 0xFFFFB703,
            spriteKey = "botamon",
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "koromon",
                    minLevel = 2,
                    minMeals = 2,
                    requirementSummary = "Reach Lv. 2 & feed 2 meals"
                )
            )
        ),
        DigimonSpecies(
            id = "punimon",
            name = "Punimon",
            stage = DigimonStage.FRESH,
            attribute = DigimonAttribute.FREE,
            type = "Slime",
            bio = "A bouncy crimson-pink slime Digimon crowned with three squishy horn-like feelers. It senses nearby data currents with its antennae and loves energetic play.",
            signatureMove = "Acid Bubble",
            signatureMoveDesc = "Launches elastic crimson bubbles from its tiny mouth.",
            baseStrength = 9,
            baseAgility = 11,
            baseDefense = 8,
            primaryHex = 0xFFE63946,
            accentHex = 0xFFFFD166,
            spriteKey = "punimon",
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "tsunomon",
                    minLevel = 2,
                    minMeals = 2,
                    requirementSummary = "Reach Lv. 2 & feed 2 meals"
                )
            )
        ),
        DigimonSpecies(
            id = "pabumon",
            name = "Pabumon",
            stage = DigimonStage.FRESH,
            attribute = DigimonAttribute.FREE,
            type = "Slime",
            bio = "A translucent mint-green gel Digimon with a pacifier-shaped mouth. Though fragile, its dense outer membrane absorbs shocks surprisingly well.",
            signatureMove = "Adhesive Bubble",
            signatureMoveDesc = "Blows sticky emerald bubbles that slow down approaching foes.",
            baseStrength = 8,
            baseAgility = 9,
            baseDefense = 11,
            primaryHex = 0xFF52B788,
            accentHex = 0xFFB7E4C7,
            spriteKey = "pabumon",
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "motimon",
                    minLevel = 2,
                    minMeals = 2,
                    requirementSummary = "Reach Lv. 2 & feed 2 meals"
                )
            )
        ),

        // ==================== IN-TRAINING (BABY II) ====================
        DigimonSpecies(
            id = "koromon",
            name = "Koromon",
            stage = DigimonStage.IN_TRAINING,
            attribute = DigimonAttribute.FREE,
            type = "Lesser",
            bio = "A round pink Digimon with long floppy ears and a ferocious appetite. Once its fuzz sheds, its fighting spirit awakens—bounding eagerly toward any challenger.",
            signatureMove = "Bubble Blow",
            signatureMoveDesc = "Fires a rapid burst of pressurized pink bubbles.",
            baseStrength = 18,
            baseAgility = 16,
            baseDefense = 14,
            primaryHex = 0xFFFF758F,
            accentHex = 0xFFFF4D6D,
            spriteKey = "koromon",
            preEvolutions = listOf("botamon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "agumon",
                    minLevel = 4,
                    minTrainings = 3,
                    requirementSummary = "Lv. 4 & 3 Trainings (Classic Courage path)"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "guilmon",
                    minLevel = 4,
                    minWins = 2,
                    minStrength = 20,
                    requirementSummary = "Lv. 4, 2 Battle Wins & 20 STR (Crimson path)"
                )
            )
        ),
        DigimonSpecies(
            id = "tsunomon",
            name = "Tsunomon",
            stage = DigimonStage.IN_TRAINING,
            attribute = DigimonAttribute.FREE,
            type = "Lesser",
            bio = "A feisty orange fur-ball Digimon sporting a hardened metallic horn on its forehead. Agile and curious, it charges headfirst into training drills.",
            signatureMove = "Bubble Tackle",
            signatureMoveDesc = "Dashes forward horn-first wrapped in shimmering bubbles.",
            baseStrength = 16,
            baseAgility = 20,
            baseDefense = 14,
            primaryHex = 0xFFF77F00,
            accentHex = 0xFFCBD5E1,
            spriteKey = "tsunomon",
            preEvolutions = listOf("punimon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "gabumon",
                    minLevel = 4,
                    minTrainings = 3,
                    requirementSummary = "Lv. 4 & 3 Trainings (Friendship path)"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "patamon",
                    minLevel = 4,
                    minDiscipline = 60,
                    minHappiness = 75,
                    requirementSummary = "Lv. 4, 60+ Discipline & 75+ Happy (Hope path)"
                )
            )
        ),
        DigimonSpecies(
            id = "motimon",
            name = "Motimon",
            stage = DigimonStage.IN_TRAINING,
            attribute = DigimonAttribute.FREE,
            type = "Lesser",
            bio = "A soft, mochi-like Digimon that stretches like taffy when excited. Exceptionally clever, it studies opponent patterns before springing into action.",
            signatureMove = "Elastic Bubble",
            signatureMoveDesc = "Stretches its body and launches rebounding shock bubbles.",
            baseStrength = 15,
            baseAgility = 15,
            baseDefense = 20,
            primaryHex = 0xFFFFB5A7,
            accentHex = 0xFF7209B7,
            spriteKey = "motimon",
            preEvolutions = listOf("pabumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "tentomon",
                    minLevel = 4,
                    minTrainings = 3,
                    requirementSummary = "Lv. 4 & 3 Trainings (Knowledge path)"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "gomamon",
                    minLevel = 4,
                    minHappiness = 80,
                    minMeals = 4,
                    requirementSummary = "Lv. 4, 80+ Happy & 4 Meals (Reliability path)"
                )
            )
        ),

        // ==================== ROOKIE (CHILD) ====================
        DigimonSpecies(
            id = "agumon",
            name = "Agumon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.VACCINE,
            type = "Reptile",
            bio = "A brave bipedal reptile Digimon with sharp claws and a fearless heart. The quintessential 90s Digivice partner, always hungry and ready to spit blazing fireballs.",
            signatureMove = "Pepper Breath",
            signatureMoveDesc = "Exhales a scorching fireball from its mouth at close or mid range.",
            baseStrength = 34,
            baseAgility = 28,
            baseDefense = 26,
            primaryHex = 0xFFFF9F1C,
            accentHex = 0xFFEF233C,
            spriteKey = "agumon",
            preEvolutions = listOf("koromon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "greymon",
                    minLevel = 8,
                    minWins = 5,
                    minTrainings = 6,
                    maxCareMistakes = 2,
                    requirementSummary = "Lv. 8, 5 Wins, 6 Trainings & <= 2 Care Mistakes"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "tyrannomon",
                    minLevel = 8,
                    minTrainings = 8,
                    minMeals = 8,
                    requirementSummary = "Lv. 8, 8 Trainings & 8 Meals Fed"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "devimon",
                    minLevel = 8,
                    minWins = 3,
                    minCareMistakes = 3,
                    requirementSummary = "Lv. 8, 3 Wins & 3+ Care Mistakes (Dark path)"
                )
            )
        ),
        DigimonSpecies(
            id = "gabumon",
            name = "Gabumon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.DATA,
            type = "Reptile",
            bio = "A shy reptile Digimon wearing the striped blue-and-white fur pelt of Garurumon. Though timid without its coat, wearing it fills Gabumon with fierce loyalty and icy power.",
            signatureMove = "Blue Blaster",
            signatureMoveDesc = "Fires an intense stream of sub-zero azure flames.",
            baseStrength = 30,
            baseAgility = 35,
            baseDefense = 27,
            primaryHex = 0xFF3A86FF,
            accentHex = 0xFFF8FAFC,
            spriteKey = "gabumon",
            preEvolutions = listOf("tsunomon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "garurumon",
                    minLevel = 8,
                    minWins = 5,
                    minAgility = 38,
                    requirementSummary = "Lv. 8, 5 Wins & 38+ AGI"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "angemon",
                    minLevel = 8,
                    minDiscipline = 80,
                    minHappiness = 85,
                    requirementSummary = "Lv. 8, 80+ Discipline & 85+ Happy"
                )
            )
        ),
        DigimonSpecies(
            id = "patamon",
            name = "Patamon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.DATA,
            type = "Mammal",
            bio = "A cheerful mammal Digimon whose oversized bat-like ears allow it to glide through the air—just barely. Beneath its gentle demeanor sleeps ancient celestial data.",
            signatureMove = "Boom Bubble",
            signatureMoveDesc = "Inhales deeply and blasts a pressurized burst of air.",
            baseStrength = 28,
            baseAgility = 32,
            baseDefense = 30,
            primaryHex = 0xFFF4A261,
            accentHex = 0xFFFFF1E6,
            spriteKey = "patamon",
            preEvolutions = listOf("tsunomon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "angemon",
                    minLevel = 8,
                    minWins = 4,
                    minDiscipline = 70,
                    requirementSummary = "Lv. 8, 4 Wins & 70+ Discipline"
                )
            )
        ),
        DigimonSpecies(
            id = "tentomon",
            name = "Tentomon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.VACCINE,
            type = "Insectoid",
            bio = "A polite, analytical insectoid Digimon encased in a crimson carapace. Six nimble limbs and crackling electric antennae make it a sharp tactician.",
            signatureMove = "Super Shocker",
            signatureMoveDesc = "Amplifies static electricity in its antennae to zap enemies.",
            baseStrength = 29,
            baseAgility = 30,
            baseDefense = 34,
            primaryHex = 0xFFD90429,
            accentHex = 0xFF38BDF8,
            spriteKey = "tentomon",
            preEvolutions = listOf("motimon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "kabuterimon",
                    minLevel = 8,
                    minTrainings = 6,
                    minDefense = 36,
                    requirementSummary = "Lv. 8, 6 Trainings & 36+ DEF"
                )
            )
        ),
        DigimonSpecies(
            id = "gomamon",
            name = "Gomamon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.VACCINE,
            type = "Sea Animal",
            bio = "A playful sea-animal Digimon insulated by thick white fur and crimson markings. It commands schools of tiny digital fish and swims effortlessly through icy oceans.",
            signatureMove = "Marching Fishes",
            signatureMoveDesc = "Summons a shimmering swarm of fish to overwhelm opponents.",
            baseStrength = 30,
            baseAgility = 29,
            baseDefense = 33,
            primaryHex = 0xFFE2E8F0,
            accentHex = 0xFF7C3AED,
            spriteKey = "gomamon",
            preEvolutions = listOf("motimon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "ikkakumon",
                    minLevel = 8,
                    minWins = 5,
                    minHappiness = 75,
                    requirementSummary = "Lv. 8, 5 Wins & 75+ Happy"
                )
            )
        ),
        DigimonSpecies(
            id = "guilmon",
            name = "Guilmon",
            stage = DigimonStage.ROOKIE,
            attribute = DigimonAttribute.VIRUS,
            type = "Reptile",
            bio = "A crimson dinosaur Digimon bearing the Digital Hazard mark on its chest. Innocent yet terrifyingly strong, it channels wild plasma when battling tough rivals.",
            signatureMove = "Pyro Sphere",
            signatureMoveDesc = "Hurls a concentrated orb of crimson thermal plasma.",
            baseStrength = 37,
            baseAgility = 30,
            baseDefense = 26,
            primaryHex = 0xFFD62828,
            accentHex = 0xFFCBD5E1,
            spriteKey = "guilmon",
            preEvolutions = listOf("koromon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "growlmon",
                    minLevel = 8,
                    minWins = 6,
                    minStrength = 40,
                    requirementSummary = "Lv. 8, 6 Wins & 40+ STR"
                )
            )
        ),

        // ==================== CHAMPION (ADULT) ====================
        DigimonSpecies(
            id = "greymon",
            name = "Greymon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VACCINE,
            type = "Dinosaur",
            bio = "A towering orange dinosaur Digimon whose skull is encased in an armored carapace like a rhinoceros beetle. Highly intelligent and courageous, its mega-flames incinerate threats.",
            signatureMove = "Nova Blast",
            signatureMoveDesc = "Unleashes an ultra-high-temperature flame column that scorches the arena.",
            baseStrength = 64,
            baseAgility = 48,
            baseDefense = 52,
            primaryHex = 0xFFFB8500,
            accentHex = 0xFF023E8A,
            spriteKey = "greymon",
            preEvolutions = listOf("agumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "metalgreymon",
                    minLevel = 14,
                    minWins = 12,
                    minTrainings = 12,
                    maxCareMistakes = 2,
                    requirementSummary = "Lv. 14, 12 Wins, 12 Trainings & <= 2 Care Mistakes"
                ),
                EvolutionMilestone(
                    targetSpeciesId = "skullgreymon",
                    minLevel = 14,
                    minWins = 10,
                    minCareMistakes = 4,
                    requirementSummary = "Lv. 14, 10 Wins & 4+ Care Mistakes (Dark path)"
                )
            )
        ),
        DigimonSpecies(
            id = "tyrannomon",
            name = "Tyrannomon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.DATA,
            type = "Dinosaur",
            bio = "The original crimson dinosaur Digimon featured on the first 90s V-Pet! Gentle when tamed yet devastating in combat, it sweeps enemies aside with its colossal tail.",
            signatureMove = "Blaze Blast",
            signatureMoveDesc = "Breathes a sweeping crimson wave of prehistoric fire.",
            baseStrength = 60,
            baseAgility = 46,
            baseDefense = 56,
            primaryHex = 0xFFE63946,
            accentHex = 0xFF2EC4B6,
            spriteKey = "tyrannomon",
            preEvolutions = listOf("agumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "metalgreymon",
                    minLevel = 14,
                    minWins = 12,
                    minStrength = 70,
                    requirementSummary = "Lv. 14, 12 Wins & 70+ STR"
                )
            )
        ),
        DigimonSpecies(
            id = "garurumon",
            name = "Garurumon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.DATA,
            type = "Beast",
            bio = "A swift lupine Digimon cloaked in blue-and-silver fur harder than mythril. It dashes faster than the eye can track and exhales freezing blue fire.",
            signatureMove = "Howling Blaster",
            signatureMoveDesc = "Roars out a superheated torrent of brilliant blue flame.",
            baseStrength = 56,
            baseAgility = 66,
            baseDefense = 48,
            primaryHex = 0xFF4CC9F0,
            accentHex = 0xFF1D3557,
            spriteKey = "garurumon",
            preEvolutions = listOf("gabumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "weregarurumon",
                    minLevel = 14,
                    minWins = 12,
                    minAgility = 72,
                    requirementSummary = "Lv. 14, 12 Wins & 72+ AGI"
                )
            )
        ),
        DigimonSpecies(
            id = "angemon",
            name = "Angemon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VACCINE,
            type = "Angel",
            bio = "A radiant six-winged Angel Digimon clad in pure white cloth and golden armor. Guided by unwavering discipline, it purifies dark virus data with holy strikes.",
            signatureMove = "Hand of Fate",
            signatureMoveDesc = "Strikes with a golden fist brimming with sacred light.",
            baseStrength = 58,
            baseAgility = 58,
            baseDefense = 54,
            primaryHex = 0xFFF8FAFC,
            accentHex = 0xFFFACC15,
            spriteKey = "angemon",
            preEvolutions = listOf("patamon", "gabumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "magnaangemon",
                    minLevel = 14,
                    minWins = 11,
                    minDiscipline = 80,
                    requirementSummary = "Lv. 14, 11 Wins & 80+ Discipline"
                )
            )
        ),
        DigimonSpecies(
            id = "kabuterimon",
            name = "Kabuterimon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VACCINE,
            type = "Insectoid",
            bio = "A four-armed sapphire beetle Digimon with a massive horned crest and thunderous wings. Its chitinous armor shrugs off heavy impacts in fierce arenas.",
            signatureMove = "Electro Shocker",
            signatureMoveDesc = "Fires a crackling sphere of high-voltage lightning.",
            baseStrength = 55,
            baseAgility = 52,
            baseDefense = 64,
            primaryHex = 0xFF2563EB,
            accentHex = 0xFF94A3B8,
            spriteKey = "kabuterimon",
            preEvolutions = listOf("tentomon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "megakabuterimon",
                    minLevel = 14,
                    minTrainings = 12,
                    minDefense = 70,
                    requirementSummary = "Lv. 14, 12 Trainings & 70+ DEF"
                )
            )
        ),
        DigimonSpecies(
            id = "ikkakumon",
            name = "Ikkakumon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VACCINE,
            type = "Sea Animal",
            bio = "A mammoth horned walrus Digimon whose dense white pelt protects it in arctic depths. Its detachable horn houses a heat-seeking torpedo missile!",
            signatureMove = "Harpoon Torpedo",
            signatureMoveDesc = "Launches its regenerative horn like a guided missile.",
            baseStrength = 60,
            baseAgility = 46,
            baseDefense = 62,
            primaryHex = 0xFFE2E8F0,
            accentHex = 0xFFEA580C,
            spriteKey = "ikkakumon",
            preEvolutions = listOf("gomamon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "zudomon",
                    minLevel = 14,
                    minWins = 11,
                    minHappiness = 80,
                    requirementSummary = "Lv. 14, 11 Wins & 80+ Happy"
                )
            )
        ),
        DigimonSpecies(
            id = "growlmon",
            name = "Growlmon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VIRUS,
            type = "Dark Dragon",
            bio = "A towering crimson dragon Digimon with razor-sharp elbow blades and silver hair. Though fierce in battle, it remains fiercely protective of its Tamer.",
            signatureMove = "Exhaust Flame",
            signatureMoveDesc = "Breathes an explosive shockwave of blistering crimson fire.",
            baseStrength = 68,
            baseAgility = 50,
            baseDefense = 50,
            primaryHex = 0xFFB91C1C,
            accentHex = 0xFF1E293B,
            spriteKey = "growlmon",
            preEvolutions = listOf("guilmon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "wargrowlmon",
                    minLevel = 14,
                    minWins = 13,
                    minStrength = 75,
                    requirementSummary = "Lv. 14, 13 Wins & 75+ STR"
                )
            )
        ),
        DigimonSpecies(
            id = "devimon",
            name = "Devimon",
            stage = DigimonStage.CHAMPION,
            attribute = DigimonAttribute.VIRUS,
            type = "Fallen Angel",
            bio = "A towering obsidian-winged Fallen Angel Digimon whose eyes glow crimson in the dark. Forged through harsh care mistakes, it commands shadows with icy precision.",
            signatureMove = "Touch of Evil",
            signatureMoveDesc = "Extends pitch-black claws to strike directly at enemy data.",
            baseStrength = 63,
            baseAgility = 58,
            baseDefense = 49,
            primaryHex = 0xFF1E1B4B,
            accentHex = 0xFFDC2626,
            spriteKey = "devimon",
            preEvolutions = listOf("agumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "skullgreymon",
                    minLevel = 14,
                    minWins = 12,
                    requirementSummary = "Lv. 14 & 12 Wins"
                )
            )
        ),

        // ==================== ULTIMATE (PERFECT) ====================
        DigimonSpecies(
            id = "metalgreymon",
            name = "MetalGreymon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VACCINE,
            type = "Cyborg",
            bio = "A mechanized Cyborg Digimon whose upper body and left arm have been rebuilt with Chrome Digizoid steel. Its chest hatch fires nuclear-grade organic missiles.",
            signatureMove = "Giga Blaster",
            signatureMoveDesc = "Fires twin organic missiles from the armored hatches on its chest.",
            baseStrength = 104,
            baseAgility = 78,
            baseDefense = 88,
            primaryHex = 0xFFF97316,
            accentHex = 0xFF94A3B8,
            spriteKey = "metalgreymon",
            preEvolutions = listOf("greymon", "tyrannomon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "wargreymon",
                    minLevel = 22,
                    minWins = 24,
                    minTrainings = 20,
                    requirementSummary = "Lv. 22, 24 Wins & 20 Trainings"
                )
            )
        ),
        DigimonSpecies(
            id = "weregarurumon",
            name = "WereGarurumon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.DATA,
            type = "Beast Man",
            bio = "A bipedal martial-arts wolf warrior boasting unmatched leg strength and blinding speed. Clad in denim and steel knuckles, it overwhelms heavy armor with relentless combos.",
            signatureMove = "Wolf Claw",
            signatureMoveDesc = "Slashes targets in mid-air with razor-sharp knuckle blades.",
            baseStrength = 92,
            baseAgility = 108,
            baseDefense = 76,
            primaryHex = 0xFF38BDF8,
            accentHex = 0xFF334155,
            spriteKey = "weregarurumon",
            preEvolutions = listOf("garurumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "metalgarurumon",
                    minLevel = 22,
                    minWins = 24,
                    minAgility = 115,
                    requirementSummary = "Lv. 22, 24 Wins & 115+ AGI"
                )
            )
        ),
        DigimonSpecies(
            id = "magnaangemon",
            name = "MagnaAngemon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VACCINE,
            type = "Archangel",
            bio = "An eight-winged Archangel Digimon entrusted with maintaining order in the Digital World. Its right arm brandishes Excalibur, while its Gate of Destiny banishes chaos.",
            signatureMove = "Gate of Destiny",
            signatureMoveDesc = "Opens a dimensional portal of pure light to seal away foes.",
            baseStrength = 96,
            baseAgility = 92,
            baseDefense = 88,
            primaryHex = 0xFFE0E7FF,
            accentHex = 0xFFA855F7,
            spriteKey = "magnaangemon",
            preEvolutions = listOf("angemon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "seraphimon",
                    minLevel = 22,
                    minWins = 22,
                    minDiscipline = 85,
                    requirementSummary = "Lv. 22, 22 Wins & 85+ Discipline"
                )
            )
        ),
        DigimonSpecies(
            id = "megakabuterimon",
            name = "MegaKabuterimon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VACCINE,
            type = "Insectoid",
            bio = "A colossal scarlet rhinoceros-beetle Digimon sporting reinforced flying armor and a towering horn. It crushes boulders with raw kinetic force.",
            signatureMove = "Horn Buster",
            signatureMoveDesc = "Channels colossal kinetic energy through its scarlet horn.",
            baseStrength = 94,
            baseAgility = 76,
            baseDefense = 106,
            primaryHex = 0xFFDC2626,
            accentHex = 0xFF64748B,
            spriteKey = "megakabuterimon",
            preEvolutions = listOf("kabuterimon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "herculeskabuterimon",
                    minLevel = 22,
                    minTrainings = 22,
                    minDefense = 110,
                    requirementSummary = "Lv. 22, 22 Trainings & 110+ DEF"
                )
            )
        ),
        DigimonSpecies(
            id = "zudomon",
            name = "Zudomon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VACCINE,
            type = "Sea Animal",
            bio = "A muscular sea-beast warrior wearing a spiked carapace shell and wielding Thor's Hammer forged from Chrome Digizoid. Every strike shakes the earth with lightning.",
            signatureMove = "Vulcan's Hammer",
            signatureMoveDesc = "Slams its massive Chrome Digizoid hammer to summon lightning sparks.",
            baseStrength = 100,
            baseAgility = 74,
            baseDefense = 102,
            primaryHex = 0xFF0EA5E9,
            accentHex = 0xFFF59E0B,
            spriteKey = "zudomon",
            preEvolutions = listOf("ikkakumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "vikemon",
                    minLevel = 22,
                    minWins = 22,
                    minHappiness = 85,
                    requirementSummary = "Lv. 22, 22 Wins & 85+ Happy"
                )
            )
        ),
        DigimonSpecies(
            id = "wargrowlmon",
            name = "WarGrowlmon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VIRUS,
            type = "Cyborg",
            bio = "A heavy-armored crimson Cyborg Dragon armed with twin Pendulum Blades and twin chest boosters. Its roaring energy cannons turn battlefields to ash.",
            signatureMove = "Atomic Blaster",
            signatureMoveDesc = "Unleashes twin crimson particle beams from its chest cannons.",
            baseStrength = 108,
            baseAgility = 82,
            baseDefense = 84,
            primaryHex = 0xFFDC2626,
            accentHex = 0xFF94A3B8,
            spriteKey = "wargrowlmon",
            preEvolutions = listOf("growlmon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "gallantmon",
                    minLevel = 22,
                    minWins = 24,
                    minDiscipline = 75,
                    requirementSummary = "Lv. 22, 24 Wins & 75+ Discipline"
                )
            )
        ),
        DigimonSpecies(
            id = "skullgreymon",
            name = "SkullGreymon",
            stage = DigimonStage.ULTIMATE,
            attribute = DigimonAttribute.VIRUS,
            type = "Skeleton",
            bio = "A fearsome skeletal dragon Digimon born from unchecked combat instinct. Devoid of skin or hesitation, it fires living shark-shaped missiles from its spine.",
            signatureMove = "Dark Shot",
            signatureMoveDesc = "Launches a supersonic organic missile from its exposed ribcage.",
            baseStrength = 112,
            baseAgility = 80,
            baseDefense = 80,
            primaryHex = 0xFFE2E8F0,
            accentHex = 0xFF9333EA,
            spriteKey = "skullgreymon",
            preEvolutions = listOf("greymon", "devimon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "machinedramon",
                    minLevel = 22,
                    minWins = 24,
                    requirementSummary = "Lv. 22 & 24 Wins"
                )
            )
        ),

        // ==================== MEGA (ULTIMATE) ====================
        DigimonSpecies(
            id = "wargreymon",
            name = "WarGreymon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VACCINE,
            type = "Dragon Man",
            bio = "The ultimate Dragon Warrior clad in golden Chrome Digizoid armor and twin Dramon Killer gauntlets. Its Brave Shield on its back bears the Crest of Courage.",
            signatureMove = "Terra Force",
            signatureMoveDesc = "Gathers atmospheric energy into a colossal blazing solar sphere.",
            baseStrength = 160,
            baseAgility = 132,
            baseDefense = 138,
            primaryHex = 0xFFF59E0B,
            accentHex = 0xFFCBD5E1,
            spriteKey = "wargreymon",
            preEvolutions = listOf("metalgreymon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "omnimon",
                    minLevel = 30,
                    minWins = 40,
                    minTrainings = 30,
                    requirementSummary = "Lv. 30, 40 Wins & 30 Trainings (Royal Knight Fusion)"
                )
            )
        ),
        DigimonSpecies(
            id = "metalgarurumon",
            name = "MetalGarurumon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.DATA,
            type = "Cyborg",
            bio = "A supersonic mechanized wolf Digimon equipped with hidden missiles, laser sights, and sub-zero beam cannons across every inch of its Chrome Digizoid chassis.",
            signatureMove = "Metal Wolf Claw",
            signatureMoveDesc = "Exhales an absolute-zero freezing beam that crystallizes targets.",
            baseStrength = 144,
            baseAgility = 162,
            baseDefense = 124,
            primaryHex = 0xFF3B82F6,
            accentHex = 0xFFE2E8F0,
            spriteKey = "metalgarurumon",
            preEvolutions = listOf("weregarurumon"),
            evolutions = listOf(
                EvolutionMilestone(
                    targetSpeciesId = "omnimon",
                    minLevel = 30,
                    minWins = 40,
                    minTrainings = 30,
                    requirementSummary = "Lv. 30, 40 Wins & 30 Trainings (Royal Knight Fusion)"
                )
            )
        ),
        DigimonSpecies(
            id = "seraphimon",
            name = "Seraphimon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VACCINE,
            type = "Seraph",
            bio = "The highest-ranking Seraph Digimon adorned with ten shimmering golden wings and silver-blue armor. It commands the heavenly laws of light across the Digital World.",
            signatureMove = "Strike of the Seven Stars",
            signatureMoveDesc = "Summons seven superheated spheres of celestial light.",
            baseStrength = 148,
            baseAgility = 142,
            baseDefense = 140,
            primaryHex = 0xFF38BDF8,
            accentHex = 0xFFFACC15,
            spriteKey = "seraphimon",
            preEvolutions = listOf("magnaangemon")
        ),
        DigimonSpecies(
            id = "herculeskabuterimon",
            name = "HerculesKabuterimon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VACCINE,
            type = "Insectoid",
            bio = "A dazzling golden beetle colossus combining the giant horn of Kabuterimon and pincers of Kuwagamon. It flashes through the sky at Mach speed.",
            signatureMove = "Giga Scissor Claw",
            signatureMoveDesc = "Fires a golden mega-lightning wave from its twin pincers.",
            baseStrength = 146,
            baseAgility = 136,
            baseDefense = 154,
            primaryHex = 0xFFEAB308,
            accentHex = 0xFF1E293B,
            spriteKey = "herculeskabuterimon",
            preEvolutions = listOf("megakabuterimon")
        ),
        DigimonSpecies(
            id = "vikemon",
            name = "Vikemon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.FREE,
            type = "Beast Man",
            bio = "The unyielding Viking warlord of frozen seas, wielding twin Mjolnir morning-star flails capable of shattering mountains and freezing ocean tides.",
            signatureMove = "Arctic Blizzard",
            signatureMoveDesc = "Freezes the air to absolute zero before shattering foes with twin flails.",
            baseStrength = 152,
            baseAgility = 122,
            baseDefense = 156,
            primaryHex = 0xFFF1F5F9,
            accentHex = 0xFF0284C7,
            spriteKey = "vikemon",
            preEvolutions = listOf("zudomon")
        ),
        DigimonSpecies(
            id = "gallantmon",
            name = "Gallantmon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VIRUS,
            type = "Exalted Knight",
            bio = "A noble Royal Knight forged from 99.9% refined Chrome Digizoid. Carrying the sacred lance Gram and shield Aegis, it upholds chivalry despite its Virus attribute.",
            signatureMove = "Lightning Joust",
            signatureMoveDesc = "Charges with the holy lance Gram to unleash a purifying shockwave.",
            baseStrength = 158,
            baseAgility = 140,
            baseDefense = 136,
            primaryHex = 0xFFE2E8F0,
            accentHex = 0xFFDC2626,
            spriteKey = "gallantmon",
            preEvolutions = listOf("wargrowlmon")
        ),
        DigimonSpecies(
            id = "machinedramon",
            name = "Machinedramon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VIRUS,
            type = "Machine",
            bio = "A colossal mechanized dragon assembled from the strongest parts of cyborg Digimon. Twin Infinity Cannons mounted on its back deliver overwhelming digital devastation.",
            signatureMove = "Giga Cannon",
            signatureMoveDesc = "Fires twin hyper-energy beams from its shoulder-mounted artillery.",
            baseStrength = 164,
            baseAgility = 118,
            baseDefense = 154,
            primaryHex = 0xFF94A3B8,
            accentHex = 0xFFEF4444,
            spriteKey = "machinedramon",
            preEvolutions = listOf("skullgreymon")
        ),
        DigimonSpecies(
            id = "omnimon",
            name = "Omnimon",
            stage = DigimonStage.MEGA,
            attribute = DigimonAttribute.VACCINE,
            type = "Holy Knight",
            bio = "A legendary Royal Knight born from the fusion of WarGreymon and MetalGarurumon. Its left arm wields the Grey Sword and its right arm houses the Garuru Cannon.",
            signatureMove = "Transcendent Sword",
            signatureMoveDesc = "Cleaves the battlefield with a blazing golden blade inscribed with digital runes.",
            baseStrength = 190,
            baseAgility = 170,
            baseDefense = 165,
            primaryHex = 0xFFF8FAFC,
            accentHex = 0xFF06B6D4,
            spriteKey = "omnimon",
            preEvolutions = listOf("wargreymon", "metalgarurumon")
        )
    )

    private val byId: Map<String, DigimonSpecies> = allSpecies.associateBy { it.id }

    fun getById(id: String): DigimonSpecies = byId[id] ?: allSpecies.first()

    fun getOpponentsForStage(stage: DigimonStage): List<DigimonSpecies> {
        val targetOrders = when (stage) {
            DigimonStage.FRESH -> listOf(0, 1)
            DigimonStage.IN_TRAINING -> listOf(1, 2)
            DigimonStage.ROOKIE -> listOf(2, 3)
            DigimonStage.CHAMPION -> listOf(3, 4)
            DigimonStage.ULTIMATE -> listOf(4, 5)
            DigimonStage.MEGA -> listOf(4, 5)
        }
        return allSpecies.filter { it.stage.order in targetOrders }
    }

    fun isMilestoneMet(partner: LocalPartner, milestone: EvolutionMilestone): Boolean {
        if (partner.level < milestone.minLevel) return false
        if (partner.wins < milestone.minWins) return false
        if (partner.trainingCount < milestone.minTrainings) return false
        if (partner.mealsFed < milestone.minMeals) return false
        if (partner.discipline < milestone.minDiscipline) return false
        if (partner.happiness < milestone.minHappiness) return false
        if (partner.strength < milestone.minStrength) return false
        if (partner.agility < milestone.minAgility) return false
        if (partner.defense < milestone.minDefense) return false
        if (partner.careMistakes < milestone.minCareMistakes) return false
        val maxMistakes = milestone.maxCareMistakes
        if (maxMistakes != null && partner.careMistakes > maxMistakes) return false
        return true
    }

    fun readyEvolutions(partner: LocalPartner): List<EvolutionMilestone> {
        val species = getById(partner.speciesId)
        return species.evolutions.filter { isMilestoneMet(partner, it) }
    }

    fun xpForNextLevel(level: Int): Int = 45 + level * level * 12
}
