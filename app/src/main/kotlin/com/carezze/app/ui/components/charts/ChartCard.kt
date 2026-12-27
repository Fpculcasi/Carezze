package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fpculcasi.carezze.ui.components.BrandChip
import com.fpculcasi.carezze.ui.components.BrandSurface
import com.fpculcasi.carezze.ui.theme.BrandTheme
import com.fpculcasi.carezze.ui.theme.BrandType

/** Card "stile B": categoria, valore grande + unità, chip, selettore (trailing) e contenuto (grafico). */
@Composable
fun ChartCard(
    kind: String,
    headline: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    chip: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BrandSurface(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(kind.uppercase(), color = BrandTheme.colors.kind, style = BrandType.KindLabel)
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        headline,
                        color = BrandTheme.colors.onSurface,
                        style = BrandType.Headline.copy(fontSize = 32.sp),
                    )
                    if (unit != null) Text(unit, color = BrandTheme.colors.onSurfaceMuted, fontSize = 14.sp)
                }
                if (chip != null) BrandChip(chip)
            }
            trailing?.invoke()
        }
        content()
    }
}
