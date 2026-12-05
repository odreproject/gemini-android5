package com.odregemini.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odregemini.app.model.GeminiLivePhase
import com.odregemini.app.model.GeminiLiveState
import com.odregemini.app.ui.theme.GeminiBlue
import com.odregemini.app.ui.theme.GeminiPink
import com.odregemini.app.ui.theme.GeminiPurple

@Composable
fun GeminiLiveOverlay(
    liveState: GeminiLiveState,
    onMicTap: () -> Unit,
    onToggleMute: () -> Unit,
    onPauseOrStopSpeak: () -> Unit,
    onClose: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "live_orb")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val phaseText = when (liveState.phase) {
        GeminiLivePhase.IDLE -> "Gemini Live Siap"
        GeminiLivePhase.LISTENING -> "Mendengarkan..."
        GeminiLivePhase.THINKING -> "Memikirkan jawaban..."
        GeminiLivePhase.SPEAKING -> "Gemini Berbicara..."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0D16), Color(0xFF131314), Color(0xFF0B1221))
                )
            )
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GeminiSparkleIcon(size = 22.dp, spinning = liveState.phase == GeminiLivePhase.THINKING)
                Spacer(modifier = Modifier.size(10.dp))
                Text("Gemini Live", color = Color(0xFFE3E3E3), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("Android 5+ Mode", color = Color(0xFF8AB4F8), fontSize = 12.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                val activeScale = if (liveState.phase == GeminiLivePhase.IDLE) 0.92f else pulse
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseR = size.minDimension * 0.34f * activeScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(GeminiBlue.copy(alpha = 0.42f), Color.Transparent)
                        ),
                        radius = baseR * 1.6f
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(GeminiBlue, GeminiPurple, GeminiPink, GeminiBlue)
                        ),
                        radius = baseR
                    )
                }
                IconButton(
                    onClick = onMicTap,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF131314).copy(alpha = 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Bicara",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = phaseText,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = liveState.statusHint,
                color = Color(0xFFC4C7C5),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            if (liveState.lastUserTranscript.isNotBlank() || liveState.lastModelReply.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF1E1F20).copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (liveState.lastUserTranscript.isNotBlank()) {
                            Text(
                                text = "Anda: ${liveState.lastUserTranscript}",
                                color = Color(0xFFA8C7FA),
                                fontSize = 13.sp
                            )
                        }
                        if (liveState.lastModelReply.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = liveState.lastModelReply.take(260),
                                color = Color(0xFFE3E3E3),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF282A2C))
            ) {
                Icon(
                    imageVector = if (liveState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = "Mute",
                    tint = Color.White
                )
            }

            IconButton(
                onClick = onPauseOrStopSpeak,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF282A2C))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = "Hentikan Suara",
                    tint = Color.White
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFB3261E))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Tutup Live",
                    tint = Color.White
                )
            }
        }
    }
}
