package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.BrandTheme

/** Selettore periodo "glass" sopra il gradient (es. 30 g / 90 g / Tutto). */
@Composable
fun PeriodSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.clip(BrandShapes.Pill).background(BrandTheme.colors.glass).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Text(
                text = label,
                modifier =
                    Modifier
                        .clip(BrandShapes.Pill)
                        .background(if (selected) BrandColors.Sky else androidx.compose.ui.graphics.Color.Transparent)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(index) })
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                color = if (selected) BrandColors.OnSky else BrandTheme.colors.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
