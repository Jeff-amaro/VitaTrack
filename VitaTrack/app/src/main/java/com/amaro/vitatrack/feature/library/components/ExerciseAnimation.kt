package com.amaro.vitatrack.feature.library.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.MuscleGroup
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun ExerciseAnimation(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp
) {
    val colors = VitaTheme.colors
    val context = LocalContext.current
    val shape = RoundedCornerShape(20.dp)

    val initialImageId = remember(exercise.initialImageName) {

        context.resources.getIdentifier(
            exercise.initialImageName,
            "drawable",
            context.packageName
        )
    }

    val finalImageId = remember(exercise.finalImageName) {

        context.resources.getIdentifier(
            exercise.finalImageName,
            "drawable",
            context.packageName
        )
    }

    val canAnimate =
        initialImageId != 0 && finalImageId != 0

    val transition = rememberInfiniteTransition(
        label = "exercise_animation"
    )

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (canAnimate) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "exercise_animation_progress"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.hero)
            .semantics {
                contentDescription =
                    "Demostración de ${exercise.name}"
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            canAnimate -> {

                Image(
                    painter = painterResource(initialImageId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = ContentScale.Crop,
                    alpha = 1f - progress
                )

                Image(
                    painter = painterResource(finalImageId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = ContentScale.Crop,
                    alpha = progress
                )
            }

            initialImageId != 0 -> {

                Image(
                    painter = painterResource(initialImageId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = ContentScale.Crop
                )
            }

            finalImageId != 0 -> {

                Image(
                    painter = painterResource(finalImageId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentScale = ContentScale.Crop
                )
            }

            else -> {

                VitaIcon(
                    imageVector = exercise.muscleGroup.animationIcon(),
                    contentDescription = null,
                    tint = colors.heroText,
                    size = size / 2
                )
            }
        }
    }
}

private fun MuscleGroup.animationIcon() = when (this) {

    MuscleGroup.CHEST,
    MuscleGroup.BACK,
    MuscleGroup.SHOULDERS,
    MuscleGroup.ARMS ->
        VitaIcons.Dumbbell

    MuscleGroup.LEGS,
    MuscleGroup.GLUTES ->
        VitaIcons.PersonStanding

    MuscleGroup.CORE ->
        VitaIcons.Activity

    MuscleGroup.FULL_BODY ->
        VitaIcons.Flame
}
