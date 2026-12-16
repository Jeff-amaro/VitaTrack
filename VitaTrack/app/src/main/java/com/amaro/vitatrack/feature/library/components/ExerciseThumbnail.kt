package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.MuscleGroup
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun ExerciseThumbnail(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val colors = VitaTheme.colors
    val context = LocalContext.current
    val shape = RoundedCornerShape(16.dp)

    val imageId = remember(exercise.initialImageName) {

        context.resources.getIdentifier(
            exercise.initialImageName,
            "drawable",
            context.packageName
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.blueSoft)
            .border(
                width = 1.dp,
                color = colors.line,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (imageId != 0) {

            Image(
                painter = painterResource(imageId),
                contentDescription =
                    "Imagen de ${exercise.name}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

        } else {

            VitaIcon(
                imageVector = exercise.muscleGroup.thumbnailIcon(),
                contentDescription = null,
                tint = colors.blue,
                size = size / 2
            )
        }
    }
}

private fun MuscleGroup.thumbnailIcon() = when (this) {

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
