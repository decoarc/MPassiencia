package io.github.decarc.mpaciencia.ui.gift

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.decarc.mpaciencia.R
import io.github.decarc.mpaciencia.data.GiftStore
import io.github.decarc.mpaciencia.ui.theme.FeltEdge

private enum class GiftStage { Loading, Wrapped, Gone }

/**
 * Na primeira abertura do app, cobre a tela com um presente que se desembrulha sozinho.
 * Um toque (ou Voltar) pula. Com as animações do aparelho desligadas, vai direto ao app.
 */
@Composable
fun GiftIntro(store: GiftStore) {
    var stage by remember { mutableStateOf(GiftStage.Loading) }
    LaunchedEffect(store) {
        stage = when {
            store.isOpened() -> GiftStage.Gone
            ValueAnimator.areAnimatorsEnabled() -> GiftStage.Wrapped
            else -> {
                store.markOpened()
                GiftStage.Gone
            }
        }
    }
    when (stage) {
        // A cor do fundo da janela: enquanto a preferência carrega, o menu não pisca antes do presente.
        GiftStage.Loading -> Box(Modifier.fillMaxSize().background(FeltEdge))
        GiftStage.Wrapped -> {
            var finished by remember { mutableStateOf(false) }
            GiftUnwrapping(onFinished = { finished = true })
            LaunchedEffect(finished) {
                if (finished) {
                    store.markOpened()
                    stage = GiftStage.Gone
                }
            }
        }
        GiftStage.Gone -> Unit
    }
}

@Composable
fun GiftUnwrapping(onFinished: () -> Unit) {
    val time = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    var skipped by remember { mutableStateOf(false) }

    LaunchedEffect(skipped) {
        if (skipped) {
            alpha.animateTo(0f, tween(180))
        } else {
            alpha.animateTo(1f, tween(250))
            time.animateTo(GiftTimeline.END, tween(GiftTimeline.END.toInt(), easing = LinearEasing))
        }
        onFinished()
    }
    BackHandler { skipped = true }

    val description = stringResource(R.string.gift_description)
    Box(
        Modifier
            .fillMaxSize()
            .testTag("gift")
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.gift_skip),
            ) { skipped = true },
    ) {
        // Na entrada o presente surge do fundo verde; ao pular, some direto sobre o menu.
        if (!skipped && alpha.value < 1f) Box(Modifier.fillMaxSize().background(FeltEdge))
        GiftFrame(Modifier.graphicsLayer { this.alpha = alpha.value }) { time.value }
    }
}

/** Um quadro do presente no instante [millis]. */
@Composable
fun GiftFrame(modifier: Modifier = Modifier, millis: () -> Float) {
    Box(
        modifier.fillMaxSize().drawWithCache {
            val scene = GiftScene(size.width.toInt().coerceAtLeast(2), size.height.toInt().coerceAtLeast(2), density)
            onDrawBehind { drawIntoCanvas { scene.draw(it.nativeCanvas, millis()) } }
        },
    )
}
