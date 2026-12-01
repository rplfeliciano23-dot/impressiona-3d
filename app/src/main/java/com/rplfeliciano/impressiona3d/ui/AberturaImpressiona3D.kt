package com.rplfeliciano.impressiona3d.ui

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val FundoAbertura = Color(0xFF07111F)
private val CianoAbertura = Color(0xFF36D6E8)
private val LaranjaAbertura = Color(0xFFFF963F)
private val BrancoAbertura = Color(0xFFF4F7FC)
private val MutedAbertura = Color(0xFF91A4B8)

/** Abertura de marca curta, vetorial e leve, sem imagens externas ou dependências extras. */
@Composable
fun AberturaImpressiona3D(onConcluir: () -> Unit) {
    val movimento = rememberInfiniteTransition(label = "movimento-logo-impressiona")
    val giro = movimento.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "inclinacao-logo"
    )
    val pulso = movimento.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulso-luz"
    )

    LaunchedEffect(Unit) {
        delay(2600)
        onConcluir()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D2033), FundoAbertura, Color(0xFF050B14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val largura = size.width
            val altura = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4436D6E8), Color.Transparent),
                    center = Offset(largura * 0.5f, altura * 0.43f),
                    radius = largura * 0.62f
                ),
                radius = largura * 0.62f,
                center = Offset(largura * 0.5f, altura * 0.43f)
            )
            val grade = Color(0x142D9DB8)
            val passo = 42.dp.toPx()
            for (x in 0..(largura / passo).toInt()) {
                drawLine(grade, Offset(x * passo, 0f), Offset(x * passo, altura), 1f)
            }
            for (y in 0..(altura / passo).toInt()) {
                drawLine(grade, Offset(0f, y * passo), Offset(largura, y * passo), 1f)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "ESTÚDIO DE CRIAÇÃO DIGITAL",
                color = MutedAbertura,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.8.sp
            )
            Spacer(Modifier.height(30.dp))
            Canvas(Modifier.size(224.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val escala = size.width * 0.31f
                rotate(giro.value, pivot = Offset(cx, cy)) {
                    drawCircle(
                        color = CianoAbertura.copy(alpha = 0.10f * pulso.value),
                        radius = escala * 1.48f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = CianoAbertura.copy(alpha = 0.58f),
                        radius = escala * 1.32f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawArc(
                        color = LaranjaAbertura,
                        startAngle = 205f,
                        sweepAngle = 105f,
                        useCenter = false,
                        topLeft = Offset(cx - escala * 1.48f, cy - escala * 1.48f),
                        size = Size(escala * 2.96f, escala * 2.96f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val topo = Path().apply {
                        moveTo(cx, cy - escala)
                        lineTo(cx + escala, cy - escala * 0.48f)
                        lineTo(cx, cy + escala * 0.04f)
                        lineTo(cx - escala, cy - escala * 0.48f)
                        close()
                    }
                    val esquerda = Path().apply {
                        moveTo(cx - escala, cy - escala * 0.48f)
                        lineTo(cx, cy + escala * 0.04f)
                        lineTo(cx, cy + escala * 1.05f)
                        lineTo(cx - escala, cy + escala * 0.52f)
                        close()
                    }
                    val direita = Path().apply {
                        moveTo(cx + escala, cy - escala * 0.48f)
                        lineTo(cx, cy + escala * 0.04f)
                        lineTo(cx, cy + escala * 1.05f)
                        lineTo(cx + escala, cy + escala * 0.52f)
                        close()
                    }
                    drawPath(topo, Brush.verticalGradient(listOf(Color(0xFFB9F8FF), CianoAbertura)))
                    drawPath(esquerda, Brush.verticalGradient(listOf(Color(0xFF168EA8), Color(0xFF0C526E))))
                    drawPath(direita, Brush.verticalGradient(listOf(LaranjaAbertura, Color(0xFFB84D19))))
                    drawPath(topo, Color.White.copy(alpha = 0.82f), style = Stroke(width = 2.dp.toPx()))
                    drawPath(esquerda, Color(0xFF8DEEFF), style = Stroke(width = 1.5.dp.toPx()))
                    drawPath(direita, Color(0xFFFFC18A), style = Stroke(width = 1.5.dp.toPx()))
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = 4.dp.toPx(), center = Offset(cx, cy - escala))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "IMPRESSIONA",
                color = BrancoAbertura,
                fontSize = 29.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.2.sp
            )
            Text(
                text = "3D",
                color = CianoAbertura,
                fontSize = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 8.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "IDEIAS GANHAM FORMA.",
                color = MutedAbertura,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.1.sp
            )
            Spacer(Modifier.height(52.dp))
            Canvas(Modifier.size(width = 116.dp, height = 3.dp)) {
                drawRoundRect(Color(0xFF24384A), cornerRadius = CornerRadius(8f))
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(CianoAbertura, LaranjaAbertura)),
                    size = Size(size.width * pulso.value, size.height),
                    cornerRadius = CornerRadius(8f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "PREPARANDO SEU ESPAÇO CRIATIVO",
                color = MutedAbertura.copy(alpha = 0.82f),
                fontSize = 8.sp,
                letterSpacing = 1.6.sp
            )
        }
    }
}
