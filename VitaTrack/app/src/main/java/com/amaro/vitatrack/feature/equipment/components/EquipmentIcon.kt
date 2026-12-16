package com.amaro.vitatrack.feature.equipment.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.ExerciseMaterial

@Composable
fun EquipmentIcon(
    equipment: ExerciseMaterial,
    modifier: Modifier = Modifier.size(64.dp)
) {

    val colorScheme =
        MaterialTheme.colorScheme

    val icon =
        when (equipment) {

            ExerciseMaterial.NONE,
            ExerciseMaterial.PULL_UP_BAR ->
                VitaIcons.PersonStanding

            ExerciseMaterial.DUMBBELLS ->
                VitaIcons.Dumbbell

            ExerciseMaterial.BARBELL ->
                VitaIcons.Layers

            ExerciseMaterial.BANDS ->
                VitaIcons.Repeat

            ExerciseMaterial.KETTLEBELL ->
                VitaIcons.Zap
        }

    Box(
        modifier = modifier.background(
            color = colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp)
        ),
        contentAlignment = Alignment.Center
    ) {

        VitaIcon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.primary,
            size = 32.dp
        )
    }
}
