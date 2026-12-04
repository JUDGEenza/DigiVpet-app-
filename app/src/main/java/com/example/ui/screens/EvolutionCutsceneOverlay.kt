package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.SpriteAnimationState
import com.example.ui.sprite.PixelSpriteCanvas
import com.example.ui.theme.ColorLcdBottom
import com.example.ui.theme.ColorLcdTop
import com.example.ui.theme.DigiviceAmber
import com.example.ui.theme.DigiviceCyan
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.EvolutionCutsceneState

@Composable
fun EvolutionCutsceneOverlay(
    cutscene: EvolutionCutsceneState,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (cutscene.completed) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE6070B14))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF141C2E),
                border = BorderStroke(3.dp, DigiviceAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (cutscene.completed) "DIGIVOLUTION COMPLETE!" else "DIGIVOLUTION SEQUENCE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceCyan
                        ),
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(ColorLcdTop, ColorLcdBottom)))
                            .border(4.dp, Color(0xFF0B101B), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelSpriteCanvas(
                            species = if (cutscene.completed) cutscene.toSpecies else cutscene.fromSpecies,
                            animState = if (cutscene.completed) SpriteAnimationState.HAPPY else SpriteAnimationState.EVOLVING,
                            classicLcdMode = false,
                            modifier = Modifier.size(144.dp)
                        )
                    }

                    Text(
                        text = cutscene.phaseText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PixelFontFamily,
                            color = DigiviceAmber
                        ),
                        textAlign = TextAlign.Center
                    )

                    if (cutscene.completed) {
                        Text(
                            text = "${cutscene.toSpecies.stage.label} • ${cutscene.toSpecies.attribute.label} • Signature: ${cutscene.toSpecies.signatureMove}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFFE2E8F0),
                                fontWeight = FontWeight.SemiBold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DigiviceAmber,
                                contentColor = Color(0xFF0F172A)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("dismiss_evolution_button")
                        ) {
                            Text(
                                text = "AWESOME!",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = PixelFontFamily)
                            )
                        }
                    }
                }
            }
        }
    }
}
