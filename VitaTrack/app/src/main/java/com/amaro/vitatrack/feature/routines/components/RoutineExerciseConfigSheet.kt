package com.amaro.vitatrack.feature.routines.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaIconButton
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.RoutineExercise
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineExerciseConfigSheet(
    exerciseName: String,
    initialSets: Int,
    initialReps: Int,
    onDismiss: () -> Unit,
    onConfirm: (sets: Int, reps: Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val colors = VitaTheme.colors

    var sets by rememberSaveable(
        exerciseName,
        initialSets
    ) {
        mutableStateOf(
            initialSets.coerceIn(
                RoutineExercise.MIN_SETS,
                RoutineExercise.MAX_SETS
            )
        )
    }

    var reps by rememberSaveable(
        exerciseName,
        initialReps
    ) {
        mutableStateOf(
            initialReps.coerceIn(
                RoutineExercise.MIN_REPS,
                RoutineExercise.MAX_REPS
            )
        )
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        containerColor = colors.background,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp
        ),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = colors.line
            )
        }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal =
                        VitaDimensions.screenPadding,
                    vertical =
                        VitaDimensions.spaceMedium
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Series y repeticiones",
                    style =
                        MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = exerciseName,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            ConfigStepper(
                label = "Series",
                unit = "series",
                value = sets,
                range = RoutineExercise.MIN_SETS..
                        RoutineExercise.MAX_SETS,
                enabled = enabled,
                onValueChange = {
                    sets = it
                }
            )

            ConfigStepper(
                label = "Repeticiones",
                unit = "repeticiones",
                value = reps,
                range = RoutineExercise.MIN_REPS..
                        RoutineExercise.MAX_REPS,
                enabled = enabled,
                onValueChange = {
                    reps = it
                }
            )

            Text(
                text = "$sets × $reps repeticiones",
                modifier = Modifier.fillMaxWidth(),
                style =
                    MaterialTheme.typography.labelLarge,
                color = colors.blue,
                textAlign = TextAlign.Center
            )

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                VitaButton(
                    text = "Guardar",
                    enabled = enabled,
                    onClick = {
                        onConfirm(sets, reps)
                    }
                )

                VitaOutlinedButton(
                    text = "Cancelar",
                    enabled = enabled,
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun ConfigStepper(
    label: String,
    unit: String,
    value: Int,
    range: IntRange,
    enabled: Boolean,
    onValueChange: (Int) -> Unit
) {

    val colors = VitaTheme.colors

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
    ) {

        Text(
            text = label,
            style =
                MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            VitaIconButton(
                onClick = {
                    onValueChange(value - 1)
                },
                contentDescription = "Reducir $label",
                enabled = enabled && value > range.first,
                tint = colors.blue,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.blueSoft)
            ) {

                VitaIcon(
                    imageVector = VitaIcons.Minus,
                    contentDescription = null,
                    size = 20.dp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = value.toString(),
                    style =
                        VitaTextStyles.heroNumber.copy(
                            fontSize = 48.sp,
                            lineHeight = 50.sp
                        ),
                    color = colors.textPrimary
                )

                Text(
                    text = unit,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            VitaIconButton(
                onClick = {
                    onValueChange(value + 1)
                },
                contentDescription = "Aumentar $label",
                enabled = enabled && value < range.last,
                tint = colors.blue,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.blueSoft)
            ) {

                VitaIcon(
                    imageVector = VitaIcons.Plus,
                    contentDescription = null,
                    size = 20.dp
                )
            }
        }
    }
}
