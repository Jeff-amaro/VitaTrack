package com.amaro.vitatrack.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun VitaNavigationBar(
    currentRoute: String?,
    onDestinationClick: (VitaDestination) -> Unit
) {
    val colors = VitaTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            color = colors.line,
            thickness = VitaDimensions.hairline
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(VitaDimensions.navHeight)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VitaDestination.entries.forEach { destination ->
                val selected = currentRoute == destination.route
                val contentColor = if (selected) colors.blue else colors.textSecondary

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = selected,
                            onClick = { onDestinationClick(destination) },
                            role = Role.Tab
                        )
                        .semantics(mergeDescendants = true) {}
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VitaIcon(
                        imageVector = destination.navIcon(),
                        contentDescription = null,
                        tint = contentColor,
                        size = VitaDimensions.iconLarge
                    )
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun VitaDestination.navIcon() = when (this) {
    VitaDestination.HOME -> VitaIcons.Home
    VitaDestination.TRAINING -> VitaIcons.Dumbbell
    VitaDestination.RECORDS -> VitaIcons.ClipboardList
    VitaDestination.ANALYTICS -> VitaIcons.ChartColumn
    VitaDestination.PROFILE -> VitaIcons.User
}
