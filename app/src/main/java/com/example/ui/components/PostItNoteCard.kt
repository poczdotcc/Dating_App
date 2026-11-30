package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DatingTheme
import com.example.ui.theme.PostItMainTextStyle
import com.example.ui.theme.PostItSubTextStyle

@Composable
fun PostItNoteCard(
    archetypeTitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = DatingTheme.extendedColors
    val accessibleDesc = stringResource(R.string.postit_note_content_desc)

    Box(
        modifier = modifier
            .widthIn(max = 330.dp)
            .fillMaxWidth(0.86f)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibleDesc
            }
            .testTag("postit_note_card"),
        contentAlignment = Alignment.Center,
    ) {
        // Paper body, shadow, curl, and matte tape drawn cleanly via Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val tapeTopBleed = 14.dp.toPx()
            val paperTop = tapeTopBleed
            val paperHeight = h - tapeTopBleed

            // Layered soft shadow underneath (heavier toward bottom-right for lifted corner feel)
            val shadowPath = Path().apply {
                moveTo(w * 0.03f, paperTop + 10.dp.toPx())
                lineTo(w * 0.99f, paperTop + 12.dp.toPx())
                lineTo(w * 1.02f, h + 14.dp.toPx())
                quadraticTo(w * 0.52f, h + 8.dp.toPx(), w * 0.02f, h + 6.dp.toPx())
                close()
            }
            drawPath(
                path = shadowPath,
                color = colors.postItShadow,
            )

            // Main sticky-note sheet with subtle curled bottom-right edge
            val curlDepth = 18.dp.toPx()
            val paperPath = Path().apply {
                moveTo(0f, paperTop)
                lineTo(w, paperTop)
                lineTo(w, h - curlDepth)
                lineTo(w - curlDepth, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = paperPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.postItPaperLight,
                        colors.postItPaperBase,
                    ),
                    start = Offset(0f, paperTop),
                    end = Offset(w, h),
                ),
            )

            // Subtle top adhesive band (slightly warmer yellow)
            drawRect(
                color = colors.postItAdhesiveBand.copy(alpha = 0.55f),
                topLeft = Offset(0f, paperTop),
                size = Size(w, 26.dp.toPx()),
            )

            // Curled bottom-right paper triangle crease
            val foldPath = Path().apply {
                moveTo(w, h - curlDepth)
                lineTo(w - curlDepth, h - curlDepth)
                lineTo(w - curlDepth, h)
                close()
            }
            drawPath(
                path = foldPath,
                color = colors.postItPaperFold,
            )

            // Translucent matte tape strip slightly askew across the top center
            val tapeWidth = w * 0.34f
            val tapeHeight = 28.dp.toPx()
            rotate(degrees = -2.2f, pivot = Offset(w * 0.5f, paperTop + 4.dp.toPx())) {
                drawRoundRect(
                    color = colors.postItTape,
                    topLeft = Offset((w - tapeWidth) / 2f, 0f),
                    size = Size(tapeWidth, tapeHeight),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
            }
        }

        // Handwritten content inside the Post-it note
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 26.dp,
                    end = 26.dp,
                    top = 48.dp,
                    bottom = 30.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.postit_main_message),
                style = PostItMainTextStyle,
                color = colors.postItInk,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Hand-drawn ink underline + tiny martini glass doodle
            HandDrawnCocktailDoodle(
                modifier = Modifier.size(width = 132.dp, height = 50.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.postit_ps_format, archetypeTitle),
                style = PostItSubTextStyle,
                color = colors.postItInkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HandDrawnCocktailDoodle(
    modifier: Modifier = Modifier,
) {
    val inkColor = DatingTheme.extendedColors.postItInk

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Slight playful underline flourish on top
        val flourishPath = Path().apply {
            moveTo(w * 0.08f, h * 0.14f)
            quadraticTo(w * 0.48f, h * 0.04f, w * 0.92f, h * 0.16f)
        }
        drawPath(path = flourishPath, color = inkColor.copy(alpha = 0.65f), style = stroke)

        // Minimalist hand-sketched cocktail glass centered below
        val cx = w * 0.5f
        val glassTop = h * 0.32f
        val glassRimHalf = 13.dp.toPx()
        val bowlBottom = h * 0.62f
        val footY = h * 0.92f

        val glassPath = Path().apply {
            moveTo(cx - glassRimHalf, glassTop)
            lineTo(cx + glassRimHalf, glassTop)
            lineTo(cx, bowlBottom)
            close()
            moveTo(cx, bowlBottom)
            lineTo(cx, footY)
            moveTo(cx - glassRimHalf * 0.65f, footY)
            lineTo(cx + glassRimHalf * 0.65f, footY)
        }
        drawPath(path = glassPath, color = inkColor, style = stroke)

        // Tiny olive & toothpick skewer sticking out the right side
        val skewerPath = Path().apply {
            moveTo(cx + 2.dp.toPx(), bowlBottom - 5.dp.toPx())
            lineTo(cx + glassRimHalf * 0.85f, glassTop - 6.dp.toPx())
        }
        drawPath(path = skewerPath, color = inkColor, style = stroke)
        drawCircle(
            color = inkColor,
            radius = 3.2.dp.toPx(),
            center = Offset(cx + 5.5.dp.toPx(), glassTop + 4.dp.toPx()),
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}
