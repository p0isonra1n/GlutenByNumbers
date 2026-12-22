package com.glutenbynumbers.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.glutenbynumbers.app.model.GlutenRisk
import com.glutenbynumbers.app.ui.theme.LocalExtendedColors

fun GlutenRisk.icon(): ImageVector = when (this) {
    GlutenRisk.HIGH_RISK -> Icons.Rounded.Report
    GlutenRisk.CHECK_LABEL -> Icons.Rounded.GppMaybe
    GlutenRisk.GLUTEN_FREE -> Icons.Rounded.CheckCircle
}

@Composable
fun RiskBadge(
    risk: GlutenRisk,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = LocalExtendedColors.current.forRisk(risk)
    Surface(
        modifier = modifier,
        color = colors.background,
        contentColor = colors.foreground,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 4.dp else 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = risk.icon(),
                contentDescription = risk.badgeLabel,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Text(
                text = risk.badgeLabel,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium
            )
        }
    }
}
