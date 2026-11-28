package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.merit_recap_menu_body
import com.metrolist.shared.generated.resources.merit_recap_menu_title
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.asGlowColor
import com.metrolist.shared.ui.theme.meritGlowBrush
import com.metrolist.shared.ui.theme.meritGlowShadow
import org.jetbrains.compose.resources.stringResource

/** A glowing card that opens Merit Recap, the yearly listening story. */
@Composable
fun MeritRecapMenuCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .meritGlowShadow(shape, colorScheme.primary.asGlowColor(), 12.dp)
                .clip(shape)
                .background(meritGlowBrush(colorScheme))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = MetrolistIcons.Filled.SsidChart,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(Res.string.merit_recap_menu_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                stringResource(Res.string.merit_recap_menu_body),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
        Icon(
            imageVector = MetrolistIcons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color.White,
        )
    }
}
