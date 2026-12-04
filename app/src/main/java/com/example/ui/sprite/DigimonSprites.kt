package com.example.ui.sprite

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.model.DigimonSpecies
import com.example.model.SpriteAnimationState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 16x16 pixel-art sprite definitions for Digimon species.
 * Legend:
 * '.' = transparent
 * '#' = dark outline / LCD primary pixel
 * '1' = body primary
 * '2' = armor / crest / belly accent
 * '3' = highlight / flame / visor / glow
 * '4' = eye highlight / white specular
 */
object DigimonSprites {

    data class SpriteFrames(
        val frameA: List<String>,
        val frameB: List<String>
    )

    private val botamonA = listOf(
        "................",
        "......####......",
        "....##1111##....",
        "...#11111111#...",
        "..#1111111111#..",
        "..#1111111111#..",
        ".#111331133111#.",
        ".#111341134111#.",
        ".#111111111111#.",
        "..#1111221111#..",
        "..#1111111111#..",
        "...#11111111#...",
        "....########....",
        "................",
        "................",
        "................"
    )
    private val botamonB = listOf(
        "................",
        "................",
        "......####......",
        "....##1111##....",
        "...#11111111#...",
        "..#1111111111#..",
        "..#1133113311#..",
        ".#111341134111#.",
        ".#111111111111#.",
        ".#111122221111#.",
        "..#1111111111#..",
        "..#1111111111#..",
        "...##########...",
        "................",
        "................",
        "................"
    )

    private val punimonA = listOf(
        "....#..##..#....",
        "...#1##11##1#...",
        "...#11111111#...",
        "....#111111#....",
        "...#11111111#...",
        "..#1111111111#..",
        "..#114#11#411#..",
        "..#11##11##11#..",
        "..#1111221111#..",
        "..#1111111111#..",
        "...#11111111#...",
        "....########....",
        "................",
        "................",
        "................",
        "................"
    )
    private val punimonB = listOf(
        "................",
        "....#..##..#....",
        "...#1##11##1#...",
        "...#11111111#...",
        "...#11111111#...",
        "..#1111111111#..",
        "..#114#11#411#..",
        "..#11##11##11#..",
        ".#111112211111#.",
        ".#111111111111#.",
        "..#1111111111#..",
        "...##########...",
        "................",
        "................",
        "................",
        "................"
    )

    private val pabumonA = listOf(
        "................",
        ".....######.....",
        "...##111111##...",
        "..#1113333111#..",
        ".#111111111111#.",
        ".#11#411114#11#.",
        ".#11##1221##11#.",
        ".#111123321111#.",
        ".#111112211111#.",
        "..#1111111111#..",
        "...##111111##...",
        ".....######.....",
        "................",
        "................",
        "................",
        "................"
    )
    private val pabumonB = listOf(
        "................",
        "................",
        ".....######.....",
        "...##111111##...",
        "..#1113333111#..",
        ".#11#411114#11#.",
        ".#11##1221##11#.",
        ".#111123321111#.",
        ".#111112211111#.",
        "..#1111111111#..",
        "...##111111##...",
        ".....######.....",
        "................",
        "................",
        "................",
        "................"
    )

    private val koromonA = listOf(
        "..##........##..",
        ".#11#......#11#.",
        ".#111######111#.",
        "..#1111111111#..",
        "..#1111111111#..",
        ".#112#1111#211#.",
        ".#11#411114#11#.",
        ".#111111111111#.",
        ".#111#2222#111#.",
        "..#111####111#..",
        "...#11111111#...",
        "....########....",
        "................",
        "................",
        "................",
        "................"
    )
    private val koromonB = listOf(
        "................",
        ".##..........##.",
        "#11#..####..#11#",
        ".#11##1111##11#.",
        "..#1111111111#..",
        ".#112#1111#211#.",
        ".#11#411114#11#.",
        ".#111111111111#.",
        ".#111#2222#111#.",
        "..#111####111#..",
        "...#11111111#...",
        "....########....",
        "................",
        "................",
        "................",
        "................"
    )

    private val tsunomonA = listOf(
        "......####......",
        ".....#2222#.....",
        ".....#2332#.....",
        "...###1111###...",
        "..#1111111111#..",
        ".#111111111111#.",
        ".#11#411114#11#.",
        ".#11##1111##11#.",
        ".#111113311111#.",
        "..#1111111111#..",
        "...#11111111#...",
        "....########....",
        "................",
        "................",
        "................",
        "................"
    )
    private val tsunomonB = listOf(
        "................",
        "......####......",
        ".....#2222#.....",
        "....##2332##....",
        "..##11111111##..",
        ".#111111111111#.",
        ".#11#411114#11#.",
        ".#11##1111##11#.",
        ".#111113311111#.",
        "..#1111111111#..",
        "...##111111##...",
        ".....######.....",
        "................",
        "................",
        "................",
        "................"
    )

    private val motimonA = listOf(
        "................",
        "....########....",
        "...#11111111#...",
        "..#1111111111#..",
        ".#111111111111#.",
        ".#11#411114#11#.",
        ".#11##1111##11#.",
        ".#111112211111#.",
        "#11#11111111#11#",
        "#11#11111111#11#",
        ".##.#111111#.##.",
        ".....######.....",
        "................",
        "................",
        "................",
        "................"
    )
    private val motimonB = listOf(
        "................",
        "................",
        "....########....",
        "...#11111111#...",
        "..#1111111111#..",
        ".#11#411114#11#.",
        ".#11##1111##11#.",
        ".#111112211111#.",
        "#11#11111111#11#",
        ".##.#111111#.##.",
        ".....######.....",
        "................",
        "................",
        "................",
        "................",
        "................"
    )

    private val agumonA = listOf(
        ".....#####......",
        "....#11111#.....",
        "...#1114#11#....",
        "...#111##11#....",
        "...#11111111#...",
        "...#111####1#...",
        "....#11111#.....",
        "...#1111111#....",
        "..#11#111#11#...",
        "..#4.#111#.4#...",
        ".....#111#.#1#..",
        "....#11#11##1#..",
        "....#11#1111#...",
        "...#4#1#1#4#....",
        "...###.###......",
        "................"
    )
    private val agumonB = listOf(
        "................",
        ".....#####......",
        "....#11111#.....",
        "...#1114#11#....",
        "...#111##11#....",
        "...#11111111#...",
        "...#111####1#...",
        "....#11111#.....",
        "..#11#111#11#...",
        "..#4.#111#.4#...",
        ".....#111#..#1#.",
        "....#11#11###1#.",
        "....#11#11111#..",
        "...#4#1#1#4#....",
        "...###.###......",
        "................"
    )

    private val gabumonA = listOf(
        ".....##.........",
        "....#22#........",
        "...#1111####....",
        "..#112211111#...",
        "..#1114#1111#...",
        "..#111##1111#...",
        "...#111111#.....",
        "..#121111121#...",
        "..#112222211#...",
        "..#4.#111#.4#...",
        ".....#111#.#1#..",
        "....#11#11##1#..",
        "....#22#2211#...",
        "....#4#.#4#.....",
        "....###.###.....",
        "................"
    )
    private val gabumonB = listOf(
        "................",
        ".....##.........",
        "....#22#........",
        "...#1111####....",
        "..#112211111#...",
        "..#1114#1111#...",
        "..#111##1111#...",
        "...#111111#.....",
        "..#121111121#...",
        "..#112222211#...",
        "..#4.#111#.4#...",
        ".....#111#..#1#.",
        "....#11#11###1#.",
        "....#22#22#.....",
        "....###.###.....",
        "................"
    )

    private val patamonA = listOf(
        ".###........###.",
        "#111#......#111#",
        "#121#..##..#121#",
        ".#11###11###11#.",
        "..#1111111111#..",
        "..#11#4114#11#..",
        "..#11##11##11#..",
        "..#1112222111#..",
        "...#11222211#...",
        "...#11111111#...",
        "....#11##11#....",
        "....###..###....",
        "................",
        "................",
        "................",
        "................"
    )
    private val patamonB = listOf(
        "................",
        "..###......###..",
        ".#111#.###1111#.",
        ".#121##111#121#.",
        "..#1111111111#..",
        "..#11#4114#11#..",
        "..#11##11##11#..",
        "..#1112222111#..",
        "...#11222211#...",
        "...#11111111#...",
        "....#11##11#....",
        "....###..###....",
        "................",
        "................",
        "................",
        "................"
    )

    private val tentomonA = listOf(
        "...#........#...",
        "....#..##..#....",
        "....#111111#....",
        "...#13311331#...",
        "..#1111111111#..",
        ".#1111#11#1111#.",
        ".#111111111111#.",
        "#2#1111111111#2#",
        "..#1111111111#..",
        "#2.#11111111#.2#",
        "....#11##11#....",
        "...#2#....#2#...",
        "................",
        "................",
        "................",
        "................"
    )
    private val tentomonB = listOf(
        "................",
        "...#........#...",
        "....#..##..#....",
        "....#111111#....",
        "...#13311331#...",
        "..#1111111111#..",
        ".#1111#11#1111#.",
        "#2#1111111111#2#",
        ".#111111111111#.",
        "#2.#11111111#.2#",
        "....#11##11#....",
        "....#2#..#2#....",
        "................",
        "................",
        "................",
        "................"
    )

    private val gomamonA = listOf(
        ".....######.....",
        "....#222222#....",
        "...#11111111#...",
        "..#11#4114#11#..",
        "..#11##11##11#..",
        "..#1111221111#..",
        "...#11111111#...",
        "..#1112112111#..",
        ".#11#111111#11#.",
        ".#11#111111#11#.",
        "..##.#1111#.##..",
        "....#111111#....",
        "...#11####11#...",
        "....##....##....",
        "................",
        "................"
    )
    private val gomamonB = listOf(
        "................",
        ".....######.....",
        "....#222222#....",
        "...#11111111#...",
        "..#11#4114#11#..",
        "..#11##11##11#..",
        "..#1111221111#..",
        "...#11111111#...",
        ".#11#121121#11#.",
        ".#11#111111#11#.",
        "..##.#1111#.##..",
        "....#111111#....",
        "...#11####11#...",
        "....##....##....",
        "................",
        "................"
    )

    private val greymonA = listOf(
        "...#...##.......",
        "..#2#.#22#......",
        "..#22##222###...",
        ".#22222222222#..",
        ".#2223#222222#..",
        ".#222##22222#...",
        "..#22222####....",
        "...#111111#.....",
        "..#11#111#11#...",
        ".#11.#121#.11#..",
        ".#4..#121#..4#..",
        ".....#111#..#1#.",
        "....#11#11##11#.",
        "...#11#.#1111#..",
        "..#4#4#.#4#4#...",
        "................"
    )
    private val greymonB = listOf(
        "................",
        "...#...##.......",
        "..#2#.#22#......",
        "..#22##222###...",
        ".#22222222222#..",
        ".#2223#222222#..",
        ".#222##22222#...",
        "..#22222####....",
        "..#11#111#11#...",
        ".#11.#121#.11#..",
        ".#4..#121#..4#..",
        ".....#111#...#1#",
        "....#11#11###1#.",
        "...#11#.#1111#..",
        "..#4#4#.#4#4#...",
        "................"
    )

    private val garurumonA = listOf(
        "....##..##......",
        "...#11##11#.....",
        "..#11111111##...",
        ".#1113#111111#..",
        ".#111##111111#..",
        "..#111111####...",
        "...#1211121#....",
        "..#1112221111#..",
        ".#112111112111#.",
        ".#1111111111#1#.",
        ".#11.#111#.11#..",
        ".#11.#111#.11#..",
        ".#4#.#4#4#.#4#..",
        "................",
        "................",
        "................"
    )
    private val garurumonB = listOf(
        "................",
        "....##..##......",
        "...#11##11#.....",
        "..#11111111##...",
        ".#1113#111111#..",
        ".#111##111111#..",
        "..#111111####...",
        "...#1211121#....",
        ".#11122221111#..",
        "#1121111121111#.",
        ".#1111111111#1#.",
        ".#11.#111#.11#..",
        ".#4#.#4#4#.#4#..",
        "................",
        "................",
        "................"
    )

    private val angemonA = listOf(
        "..##..####..##..",
        ".#41##2222##14#.",
        "#411#222222#114#",
        "#41.#113311#.14#",
        ".#..#111111#..#.",
        ".#.#11111111#.#.",
        "...#11222211#...",
        "..#11#2222#11#..",
        "..#1.#1111#.1#..",
        ".....#1111#.....",
        "....#11##11#....",
        "....#11##11#....",
        "....#22##22#....",
        "....###..###....",
        "................",
        "................"
    )
    private val angemonB = listOf(
        ".##...####...##.",
        "#41#.#2222#.#14#",
        "#411##2222##114#",
        ".#1.#113311#.1#.",
        "....#111111#....",
        "..##11111111##..",
        "..#1112222111#..",
        "..#1.#2222#.1#..",
        ".....#1111#.....",
        "....#11##11#....",
        "....#11##11#....",
        "....#22##22#....",
        "....###..###....",
        "................",
        "................",
        "................"
    )

    private val devimonA = listOf(
        ".#............#.",
        "#1#...####...#1#",
        "#11#.#1111#.#11#",
        "#111##1331##111#",
        ".#11.#1111#.11#.",
        ".#1..#1331#..1#.",
        "....#111111#....",
        "...#11#11#11#...",
        "..#11.#11#.11#..",
        "..#3..#11#..3#..",
        "......#11#......",
        ".....#1##1#.....",
        ".....#1##1#.....",
        "....#11##11#....",
        "....###..###....",
        "................"
    )
    private val devimonB = listOf(
        "................",
        ".#....####....#.",
        "#1#..#1111#..#1#",
        "#11##113311##11#",
        "#111.#1111#.111#",
        ".#1..#1331#..1#.",
        "....#111111#....",
        "...#11#11#11#...",
        "..#11.#11#.11#..",
        "..#3..#11#..3#..",
        "......#11#......",
        ".....#1##1#.....",
        ".....#1##1#.....",
        "....#11##11#....",
        "....###..###....",
        "................"
    )

    private val metalgreymonA = listOf(
        "..#....##.......",
        ".#2#..#22#......",
        ".#22##2222###...",
        "#2222223#2222#..",
        "#222222##2222#..",
        ".#222222####....",
        "#3#112222#.#4#..",
        "#3#1#2222##44#..",
        ".#.#111111#11#..",
        "...#222#11#..#..",
        "..#222.#11#.....",
        "..#44#.#11#.#1#.",
        ".......#11##11#.",
        "......#11#111#..",
        ".....#4#4#4#4#..",
        "................"
    )
    private val metalgreymonB = listOf(
        "................",
        "..#....##.......",
        ".#2#..#22#......",
        ".#22##2222###...",
        "#2222223#2222#..",
        "#222222##2222#..",
        ".#222222####....",
        "#3#112222#..#4#.",
        "#3#1#2222###44#.",
        ".#.#111111#11#..",
        "...#222#11#.....",
        "..#222.#11#..#1#",
        "..#44#.#11###1#.",
        "......#11#111#..",
        ".....#4#4#4#4#..",
        "................"
    )

    private val skullgreymonA = listOf(
        ".....#####......",
        "....#11111##....",
        "...#113#1111#...",
        "...#11##11##....",
        "....#11111#.....",
        "...#1#111#1#....",
        "..#1#13331#1#...",
        ".#11.#1#1#.11#..",
        ".#1..#111#..1#..",
        ".....#1#1#..#1#.",
        "....#11#11##11#.",
        "...#11#.#1111#..",
        "..#1#1#.#1#1#...",
        "..###.###.###...",
        "................",
        "................"
    )
    private val skullgreymonB = listOf(
        "................",
        ".....#####......",
        "....#11111##....",
        "...#113#1111#...",
        "...#11##11##....",
        "....#11111#.....",
        "...#1#111#1#....",
        "..#1#13331#1#...",
        ".#11.#1#1#.11#..",
        ".#1..#111#..1#..",
        ".....#1#1#...#1#",
        "....#11#11###1#.",
        "...#11#.#1111#..",
        "..#1#1#.#1#1#...",
        "..###.###.###...",
        "................"
    )

    private val wargreymonA = listOf(
        "..##..####..##..",
        ".#11##1111##11#.",
        "..#1112222111#..",
        "...#113##311#...",
        "..#2211111122#..",
        ".#22#113311#22#.",
        ".#22#111111#22#.",
        "#11#.#1221#.#11#",
        "#44#.#1111#.#44#",
        "#44#.#1111#.#44#",
        ".....#1111#.....",
        "....#11##11#....",
        "...#22#..#22#...",
        "...#11#..#11#...",
        "...###....###...",
        "................"
    )
    private val wargreymonB = listOf(
        "................",
        "..##..####..##..",
        ".#11##1111##11#.",
        "..#1112222111#..",
        "...#113##311#...",
        "..#2211111122#..",
        ".#22#113311#22#.",
        ".#22#111111#22#.",
        "#11#.#1221#.#11#",
        "#44#.#1111#.#44#",
        ".....#1111#.....",
        "....#11##11#....",
        "...#22#..#22#...",
        "...#11#..#11#...",
        "...###....###...",
        "................"
    )

    private val omnimonA = listOf(
        "...##..##..##...",
        "..#11##11##11#..",
        "...#11333311#...",
        "....#111111#....",
        ".###11233211###.",
        "#22#11111111#33#",
        "#22#11122111#33#",
        "#22#.#1111#.#33#",
        ".#3#.#1111#.#4#.",
        "..#3.#1111#..#..",
        "...#3#1111#.....",
        "....##1##1#.....",
        "....#11##11#....",
        "...#11#..#11#...",
        "...###....###...",
        "................"
    )
    private val omnimonB = listOf(
        "................",
        "...##..##..##...",
        "..#11##11##11#..",
        "...#11333311#...",
        ".###11233211###.",
        "#22#11111111#33#",
        "#22#11122111#33#",
        "#22#.#1111#.#33#",
        ".#3#.#1111#.#4#.",
        "..#3.#1111#..#..",
        "...#3#1111#.....",
        "....##1##1#.....",
        "....#11##11#....",
        "...#11#..#11#...",
        "...###....###...",
        "................"
    )

    private val spriteMap: Map<String, SpriteFrames> = mapOf(
        "botamon" to SpriteFrames(botamonA, botamonB),
        "punimon" to SpriteFrames(punimonA, punimonB),
        "pabumon" to SpriteFrames(pabumonA, pabumonB),
        "koromon" to SpriteFrames(koromonA, koromonB),
        "tsunomon" to SpriteFrames(tsunomonA, tsunomonB),
        "motimon" to SpriteFrames(motimonA, motimonB),
        "agumon" to SpriteFrames(agumonA, agumonB),
        "guilmon" to SpriteFrames(agumonA, agumonB),
        "gabumon" to SpriteFrames(gabumonA, gabumonB),
        "patamon" to SpriteFrames(patamonA, patamonB),
        "tentomon" to SpriteFrames(tentomonA, tentomonB),
        "gomamon" to SpriteFrames(gomamonA, gomamonB),
        "greymon" to SpriteFrames(greymonA, greymonB),
        "tyrannomon" to SpriteFrames(greymonA, greymonB),
        "growlmon" to SpriteFrames(greymonA, greymonB),
        "garurumon" to SpriteFrames(garurumonA, garurumonB),
        "ikkakumon" to SpriteFrames(gomamonA, gomamonB),
        "kabuterimon" to SpriteFrames(tentomonA, tentomonB),
        "angemon" to SpriteFrames(angemonA, angemonB),
        "devimon" to SpriteFrames(devimonA, devimonB),
        "metalgreymon" to SpriteFrames(metalgreymonA, metalgreymonB),
        "wargrowlmon" to SpriteFrames(metalgreymonA, metalgreymonB),
        "weregarurumon" to SpriteFrames(garurumonA, garurumonB),
        "magnaangemon" to SpriteFrames(angemonA, angemonB),
        "megakabuterimon" to SpriteFrames(tentomonA, tentomonB),
        "zudomon" to SpriteFrames(gomamonA, gomamonB),
        "skullgreymon" to SpriteFrames(skullgreymonA, skullgreymonB),
        "wargreymon" to SpriteFrames(wargreymonA, wargreymonB),
        "gallantmon" to SpriteFrames(wargreymonA, wargreymonB),
        "metalgarurumon" to SpriteFrames(garurumonA, garurumonB),
        "seraphimon" to SpriteFrames(angemonA, angemonB),
        "herculeskabuterimon" to SpriteFrames(tentomonA, tentomonB),
        "vikemon" to SpriteFrames(gomamonA, gomamonB),
        "machinedramon" to SpriteFrames(metalgreymonA, metalgreymonB),
        "omnimon" to SpriteFrames(omnimonA, omnimonB)
    )

    fun getFrames(spriteKey: String): SpriteFrames =
        spriteMap[spriteKey] ?: SpriteFrames(agumonA, agumonB)
}

@Composable
fun PixelSpriteCanvas(
    species: DigimonSpecies,
    animState: SpriteAnimationState,
    classicLcdMode: Boolean,
    flipped: Boolean = false,
    modifier: Modifier = Modifier
) {
    val frames = DigimonSprites.getFrames(species.spriteKey)
    val transition = rememberInfiniteTransition(label = "sprite_anim")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (animState) {
                    SpriteAnimationState.EVOLVING -> 260
                    SpriteAnimationState.TRAINING, SpriteAnimationState.ATTACKING -> 360
                    SpriteAnimationState.HIT -> 240
                    SpriteAnimationState.SLEEPING -> 1600
                    else -> 800
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "sprite_tick"
    )

    Canvas(modifier = modifier) {
        val gridSize = 16
        val pixelSize = (minOf(size.width, size.height) / (gridSize + 2)).coerceAtLeast(2f)
        val spriteSpan = pixelSize * gridSize
        val baseX = (size.width - spriteSpan) / 2f
        val baseY = (size.height - spriteSpan) / 2f

        val useFrameB = tick >= 0.5f
        val activeFrame = if (useFrameB) frames.frameB else frames.frameA

        val offsetX = when (animState) {
            SpriteAnimationState.ATTACKING -> (if (flipped) -1f else 1f) * sin(tick * Math.PI).toFloat() * pixelSize * 2.5f
            SpriteAnimationState.HIT -> (if (tick < 0.25f || (tick > 0.5f && tick < 0.75f)) -1f else 1f) * pixelSize * 0.8f
            SpriteAnimationState.TRAINING -> sin(tick * Math.PI * 2).toFloat() * pixelSize * 1.2f
            else -> 0f
        }
        val offsetY = when (animState) {
            SpriteAnimationState.HAPPY, SpriteAnimationState.EATING -> -sin(tick * Math.PI).toFloat() * pixelSize * 1.4f
            SpriteAnimationState.EVOLVING -> sin(tick * Math.PI * 4).toFloat() * pixelSize * 0.8f
            else -> 0f
        }

        val outlineColor = if (classicLcdMode) Color(0xFF1A2914) else Color(0xFF0F172A)
        val primaryColor = if (classicLcdMode) Color(0xFF283D1F) else Color(species.primaryHex)
        val accentColor = if (classicLcdMode) Color(0xFF446134) else Color(species.accentHex)
        val glowColor = if (classicLcdMode) Color(0xFF6B8A4E) else Color(0xFFFACC15)
        val highlightColor = if (classicLcdMode) Color(0xFF9BB475) else Color(0xFFF8FAFC)

        val flashHide = animState == SpriteAnimationState.HIT && (tick in 0.2f..0.4f || tick in 0.6f..0.8f)

        if (!flashHide) {
            for (row in activeFrame.indices) {
                val line = activeFrame[row]
                for (col in line.indices) {
                    val ch = line[col]
                    if (ch == '.') continue
                    val drawCol = if (flipped) (gridSize - 1 - col) else col
                    val pxColor = when (ch) {
                        '#' -> if (animState == SpriteAnimationState.EVOLVING && useFrameB) glowColor else outlineColor
                        '1' -> if (animState == SpriteAnimationState.EVOLVING && useFrameB) highlightColor else primaryColor
                        '2' -> accentColor
                        '3' -> glowColor
                        '4' -> highlightColor
                        else -> outlineColor
                    }
                    drawRect(
                        color = pxColor,
                        topLeft = Offset(
                            x = baseX + offsetX + drawCol * pixelSize,
                            y = baseY + offsetY + row * pixelSize
                        ),
                        size = Size(pixelSize + 0.5f, pixelSize + 0.5f)
                    )
                }
            }
        }

        // Overlay retro pixel effects based on animation state
        when (animState) {
            SpriteAnimationState.SLEEPING -> {
                val zColor = if (classicLcdMode) outlineColor else Color(0xFF38BDF8)
                val zY = baseY - pixelSize * (tick * 2f)
                val zX = baseX + spriteSpan * 0.78f
                // Tiny pixel 'Z'
                drawRect(zColor, Offset(zX, zY), Size(pixelSize * 3, pixelSize * 0.8f))
                drawRect(zColor, Offset(zX + pixelSize, zY + pixelSize), Size(pixelSize, pixelSize * 0.8f))
                drawRect(zColor, Offset(zX, zY + pixelSize * 2), Size(pixelSize * 3, pixelSize * 0.8f))
            }
            SpriteAnimationState.HAPPY -> {
                val hColor = if (classicLcdMode) outlineColor else Color(0xFFF43F5E)
                val hx = baseX + spriteSpan * 0.82f
                val hy = baseY + pixelSize * (1.5f - tick * 2.5f)
                drawRect(hColor, Offset(hx, hy), Size(pixelSize, pixelSize))
                drawRect(hColor, Offset(hx + pixelSize * 2, hy), Size(pixelSize, pixelSize))
                drawRect(hColor, Offset(hx, hy + pixelSize), Size(pixelSize * 3, pixelSize))
                drawRect(hColor, Offset(hx + pixelSize, hy + pixelSize * 2), Size(pixelSize, pixelSize))
            }
            SpriteAnimationState.EATING -> {
                val foodColor = if (classicLcdMode) outlineColor else Color(0xFFEF4444)
                val fx = baseX + (if (flipped) spriteSpan * 0.1f else spriteSpan * 0.8f)
                val fy = baseY + spriteSpan * 0.55f - sin(tick * Math.PI).toFloat() * pixelSize * 2f
                drawRect(foodColor, Offset(fx, fy), Size(pixelSize * 2f, pixelSize * 1.5f))
                drawRect(highlightColor, Offset(fx + pixelSize * 2f, fy + pixelSize * 0.3f), Size(pixelSize, pixelSize))
            }
            SpriteAnimationState.TRAINING -> {
                val spark = if (classicLcdMode) outlineColor else Color(0xFFFACC15)
                val sx = baseX + spriteSpan * 0.86f
                val sy = baseY + pixelSize * (2f + (tick * 3f).roundToInt())
                drawRect(spark, Offset(sx, sy), Size(pixelSize, pixelSize))
                drawRect(spark, Offset(sx - pixelSize, sy + pixelSize), Size(pixelSize * 3, pixelSize * 0.7f))
            }
            SpriteAnimationState.ATTACKING -> {
                val blastColor = if (classicLcdMode) outlineColor else Color(species.accentHex)
                val dir = if (flipped) -1f else 1f
                val bx = (size.width / 2f) + dir * (spriteSpan * 0.35f + tick * pixelSize * 5f)
                val by = size.height / 2f
                drawRect(blastColor, Offset(bx - pixelSize, by - pixelSize), Size(pixelSize * 2.5f, pixelSize * 2.5f))
                drawRect(glowColor, Offset(bx - pixelSize * 0.5f, by - pixelSize * 0.5f), Size(pixelSize * 1.4f, pixelSize * 1.4f))
            }
            SpriteAnimationState.EVOLVING -> {
                val ringColor = if (classicLcdMode) outlineColor else Color(0xFF22D3EE)
                for (i in 0 until 8) {
                    val angle = (tick * Math.PI * 2 + i * Math.PI / 4).toFloat()
                    val rx = size.width / 2f + cos(angle) * spriteSpan * 0.52f
                    val ry = size.height / 2f + sin(angle) * spriteSpan * 0.52f
                    drawRect(ringColor, Offset(rx, ry), Size(pixelSize, pixelSize))
                }
            }
            SpriteAnimationState.SICK -> {
                val sickColor = if (classicLcdMode) outlineColor else Color(0xFFA855F7)
                val sx = baseX + pixelSize
                val sy = baseY + pixelSize * (1f + tick * 1.5f)
                drawRect(sickColor, Offset(sx, sy), Size(pixelSize * 1.5f, pixelSize * 1.5f))
            }
            else -> Unit
        }
    }
}
