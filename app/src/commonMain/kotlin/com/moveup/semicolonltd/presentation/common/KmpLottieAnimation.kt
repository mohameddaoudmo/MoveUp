package com.moveup.semicolonltd.presentation.common

import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import com.moveup.semicolonltd.presentation.common.KmpLottieAnimation
import androidx.compose.ui.Modifier
import io.github.alexzhirkevich.compottie.*
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
@Composable
fun KmpLottieAnimation(
    rawResName: String,
    modifier: Modifier = Modifier,
    iterations: Int = Compottie.IterateForever
) {
    var lottieJson by remember { mutableStateOf("") }
    LaunchedEffect(rawResName) {
        try {
            lottieJson = com.moveup.semicolonltd.generated.resources.Res.readBytes("files/$rawResName.json").decodeToString()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    if (lottieJson.isNotEmpty()) {
        val composition by rememberLottieComposition {
            LottieCompositionSpec.JsonString(lottieJson)
        }
        val progress by animateLottieCompositionAsState(
            composition = composition,
            iterations = iterations
        )
        Image(
            painter = rememberLottiePainter(
                composition = composition,
                progress = { progress }
            ),
            contentDescription = null,
            modifier = modifier
        )
    }
}
