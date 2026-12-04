package com.example.model

data class DigimonShowLore(
    val animeSeries: String,
    val partnerOrRole: String,
    val showSummary: String
)

object DigimonShowLoreCatalog {
    private val entries: Map<String, DigimonShowLore> = mapOf(
        "botamon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai Kamiya's Fresh Partner",
            showSummary = "Hatched from a mysterious Digi-Egg inside Tai and Kari Kamiya's home computer in Hikarigaoka, Botamon blew tiny acid bubbles before digivolving to Koromon and defending the children against Parrotmon."
        ),
        "punimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt Ishida's Fresh Partner",
            showSummary = "Appears in flashbacks at the Village of Beginnings as Matt Ishida's earliest partner stage, bouncing cheerfully around Primary Village before evolving into Tsunomon."
        ),
        "pabumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Izzy Izumi's Fresh Partner",
            showSummary = "First glimpsed in the Village of Beginnings alongside Elecmon, Pabumon represents Izzy Izumi's curious digital partner at the very start of its lifecycle."
        ),
        "koromon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai Kamiya's In-Training Partner",
            showSummary = "Greets Tai immediately upon the DigiDestined arriving on File Island. Playful and fiercely loyal, Koromon bounces into danger to protect Tai with Bubble Blow."
        ),
        "tsunomon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt Ishida's In-Training Partner",
            showSummary = "Meets Matt Ishida on File Island and quickly proves its brave, protective streak whenever enemies threaten the DigiDestined camp."
        ),
        "motimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Izzy Izumi's In-Training Partner",
            showSummary = "Accompanies Izzy as they explore File Island's ruins and mysterious code inscriptions, matching Izzy's analytical curiosity with upbeat charm."
        ),
        "agumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai Kamiya's Rookie Partner (Crest of Courage)",
            showSummary = "The iconic orange reptile partner of Tai Kamiya. Whether tackling Kuwagamon on File Island or fighting in Odaiba, Agumon leads the DigiDestined with fearless Pepper Breath attacks."
        ),
        "gabumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt Ishida's Rookie Partner (Crest of Friendship)",
            showSummary = "Matt's devoted partner who treasures his signature blue-striped fur pelt. Quiet yet deeply perceptive, Gabumon always stands beside Matt through doubt and triumph."
        ),
        "patamon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "T.K. Takaishi's Rookie Partner (Crest of Hope)",
            showSummary = "T.K.'s cheerful winged partner who struggles at first to digivolve until the final showdown against Devimon, awakening the Crest of Hope when all seemed lost."
        ),
        "tentomon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Izzy Izumi's Rookie Partner (Crest of Knowledge)",
            showSummary = "Izzy's polite, quick-witted partner who speaks with refined Kansai flair and helps decode the Digital World's hidden networks while defending friends with Super Shocker."
        ),
        "gomamon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Joe Kido's Rookie Partner (Crest of Reliability)",
            showSummary = "Lighthearted foil to Joe Kido's worrywart personality, Gomamon rallies schools of Marching Fishes to rescue friends across rivers, islands, and the Net Ocean."
        ),
        "guilmon" to DigimonShowLore(
            animeSeries = "Digimon Tamers (2001)",
            partnerOrRole = "Takato Matsuki's Partner",
            showSummary = "Born when young Tamer Takato sketched his own original Digimon and swiped a mysterious Blue Card through his D-Power Digivice. Loves peanut-butter bread and fierce battles alike."
        ),
        "greymon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai's Champion Evolution",
            showSummary = "Makes a dramatic debut battling Shellmon on the beach of File Island, then serves as the DigiDestined's frontline powerhouse against Black Gears and Myotismon's forces."
        ),
        "tyrannomon" to DigimonShowLore(
            animeSeries = "Digimon Adventure & Original V-Pet",
            partnerOrRole = "Classic File Island Guardian",
            showSummary = "The flagship dinosaur of the original 1997 Digital Monster V-Pet and guardian of Server Continent in the animated series, renowned for raw prehistoric power."
        ),
        "garurumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt's Champion Evolution",
            showSummary = "Digivolves for the first time to rescue Matt from Seadramon's coils on File Island Lake, unleashing blinding speed and Howling Blaster."
        ),
        "angemon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "T.K.'s Champion Evolution",
            showSummary = "Descends in radiant light atop Infinity Mountain to defeat Devimon, sacrificing himself in a blaze of golden energy before returning as a Digi-Egg."
        ),
        "kabuterimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Izzy's Champion Evolution",
            showSummary = "Awakens inside the Toy Town / Andromon factory when Izzy cracks the facility's code, shattering the Black Gear menace with Electro Shocker."
        ),
        "ikkakumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Joe's Champion Evolution",
            showSummary = "Rises from the icy waters to shield Joe from Unimon and MegaSeadramon, firing its Harpoon Torpedo horn with pinpoint accuracy."
        ),
        "growlmon" to DigimonShowLore(
            animeSeries = "Digimon Tamers (2001)",
            partnerOrRole = "Takato's Champion Evolution",
            showSummary = "Digivolves in Shinjuku as Takato vows to protect Guilmon, towering over city streets with Plasma Blades and a booming Exhaust Flame."
        ),
        "devimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "First Major File Island Antagonist",
            showSummary = "Ruler of Infinity Mountain who scattered the DigiDestined using Black Gears before clashing with Angemon in one of the series' most memorable showdowns."
        ),
        "metalgreymon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai's Ultimate (Crest of Courage)",
            showSummary = "Achieved when Tai refuses to abandon Sora inside Etemon's collapsing pyramid, activating the Crest of Courage and blasting through dimensional space with Giga Blaster."
        ),
        "weregarurumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt's Ultimate (Crest of Friendship)",
            showSummary = "Emerges at Digitamamon's diner when Matt's bond with Joe rekindles the Crest of Friendship, overpowering foes with acrobatic Wolf Claw strikes."
        ),
        "magnaangemon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "T.K.'s Ultimate (Crest of Hope)",
            showSummary = "Appears atop Spiral Mountain during the desperate battle against Piedmon, opening the Gate of Destiny to seal the Dark Master away."
        ),
        "megakabuterimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Izzy's Ultimate (Crest of Knowledge)",
            showSummary = "Ignites the Crest of Knowledge inside Vademon's pocket dimension, smashing through cosmic illusions with Horn Buster."
        ),
        "zudomon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Joe's Ultimate (Crest of Reliability)",
            showSummary = "Digivolves on Odaiba's Rainbow Bridge when Joe keeps his promise to protect T.K., wielding Vulcan's Hammer to defeat MegaSeadramon."
        ),
        "wargrowlmon" to DigimonShowLore(
            animeSeries = "Digimon Tamers (2001)",
            partnerOrRole = "Takato's Matrix Evolution",
            showSummary = "Achieves Ultimate form against Mihiramon of the Devas, soaring on twin boosters and firing Atomic Blaster beams across the sky."
        ),
        "skullgreymon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai's Dark Digivolution",
            showSummary = "A cautionary dark digivolution triggered when Tai forced Agumon to eat and battle recklessly against Etemon, rampaging until its energy burned out."
        ),
        "wargreymon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Tai's Mega Form (Warp Digivolution)",
            showSummary = "Warp-digivolved through the prophecy of light and hope to confront VenomMyotismon and the Dark Masters, hurling blazing Terra Force spheres."
        ),
        "metalgarurumon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Matt's Mega Form (Warp Digivolution)",
            showSummary = "Soars through Odaiba alongside WarGreymon to vanquish VenomMyotismon and later freezes Puppetmon solid with absolute-zero beams."
        ),
        "seraphimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure 02 / Frontier",
            partnerOrRole = "Celestial Angel Mega",
            showSummary = "The golden-winged Seraph ruling the Kernel's sacred order, unleashing Strike of the Seven Stars against forces of darkness."
        ),
        "herculeskabuterimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure tri.",
            partnerOrRole = "Izzy's Mega Form",
            showSummary = "Ascends in blinding golden armor to protect the infected partners, holding back overwhelming threats with heroic resolve and Giga Scissor Claw."
        ),
        "vikemon" to DigimonShowLore(
            animeSeries = "Digimon Adventure tri.",
            partnerOrRole = "Joe's Mega Form",
            showSummary = "Charges into battle swinging twin Mjolnir flails, proving Joe's steadfast reliability by shattering Imperialdramon's defenses."
        ),
        "gallantmon" to DigimonShowLore(
            animeSeries = "Digimon Tamers (2001)",
            partnerOrRole = "Takato & Guilmon's Biomerge Mega",
            showSummary = "Born when Takato and Guilmon fuse into a crimson Royal Knight wielding the holy lance Gram and shield Aegis to confront Beelzemon and the D-Reaper."
        ),
        "machinedramon" to DigimonShowLore(
            animeSeries = "Digimon Adventure (1999)",
            partnerOrRole = "Dark Master of the Metal Empire",
            showSummary = "Commands the mechanized city atop Spiral Mountain with cold tactical precision and devastating Infinity / Giga Cannon barrages."
        ),
        "omnimon" to DigimonShowLore(
            animeSeries = "Digimon Adventure: Our War Game! (2000)",
            partnerOrRole = "Tai & Matt's DNA Fusion Mega",
            showSummary = "Forged from the hopes of children worldwide uniting WarGreymon and MetalGarurumon against Diaboromon, wielding the Transcendent Sword and Garuru Cannon."
        )
    )

    fun getFor(speciesId: String): DigimonShowLore {
        return entries[speciesId] ?: DigimonShowLore(
            animeSeries = "Digimon Animated Series",
            partnerOrRole = "Digital Monster Partner",
            showSummary = "A classic Digital Monster featured in the animated series and original 90s Digivice virtual pet roster."
        )
    }
}
