package com.fpculcasi.carezze.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.fpculcasi.carezze.MainActivity
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandSurfaceColors

/**
 * Widget in stile "Brand Gradient" (M5.7/8.7): sfondo gradient (drawable, chiaro/scuro), testo navy/bianco,
 * tile "glass" e azione primaria sky. I colori arrivano da [BrandColors] (stessa fonte dell'app).
 */
private fun fixed(color: Color) = ColorProvider(color)

/** Colore chiaro/scuro: Glance sceglie in base al tema di SISTEMA (non vede la preferenza dell'app). */
private fun themed(select: (BrandSurfaceColors) -> Color) =
    ColorProvider(day = select(BrandColors.surface(dark = false)), night = select(BrandColors.surface(dark = true)))

private val White = themed { it.onSurface }
private val WhiteMuted = themed { it.onSurfaceMuted }
private val SkyText = themed { it.kind }
private val GlassFill = themed { it.glass }
private val ChipFill = themed { it.chipBackground }
private val ChipText = themed { it.chipText }
private val WarningFill = themed { it.warningBackground }
private val WarningText = themed { it.warningText }
private val OnSky = fixed(BrandColors.OnSky)

/** Contenitore: gradient arrotondato + padding. */
@Composable
fun WidgetSurface(
    modifier: GlanceModifier = GlanceModifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_bg_brand))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        content = content,
    )
}

/** Contenitore comune dei Widget: header cliccabile (apre l'app) + contenuto. */
@Composable
fun WidgetScaffold(
    kindLabel: String,
    title: String,
    emoji: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalContext.current
    WidgetSurface {
        Row(
            modifier = GlanceModifier.fillMaxWidth().clickable(openAppAction(context)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = kindLabel.uppercase(),
                    style = TextStyle(color = SkyText, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    text = title,
                    style = TextStyle(color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
            Box(
                modifier = GlanceModifier.size(32.dp).background(GlassFill).cornerRadius(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, style = TextStyle(fontSize = 16.sp))
            }
        }
        Spacer(GlanceModifier.height(6.dp))
        content()
    }
}

@Composable
fun UnconfiguredContent(
    appWidgetId: Int,
    kindLabel: String,
) {
    val context = LocalContext.current
    WidgetSurface(modifier = GlanceModifier.clickable(configureAction(context, appWidgetId))) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = GlanceModifier.size(36.dp).background(GlassFill).cornerRadius(18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "⚙️", style = TextStyle(fontSize = 16.sp))
            }
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = kindLabel.uppercase(),
                style = TextStyle(color = SkyText, fontSize = 10.sp, fontWeight = FontWeight.Bold),
            )
            Text(
                text = context.getString(R.string.widget_configure_prompt),
                style = TextStyle(color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
fun FeedbackLine(feedback: WidgetFeedback?) {
    if (feedback == null) return
    val context = LocalContext.current
    val ok = feedback.label != context.getString(R.string.widget_error)
    val prefix = if (ok) "✓ " else ""
    Text(
        text = "$prefix${feedback.label} · ${WidgetFormatters.timeLabel(java.time.Instant.ofEpochSecond(feedback.at))}",
        style = TextStyle(color = WhiteMuted, fontSize = 11.sp),
        maxLines = 1,
    )
}

/** Tile "glass" con emoji + etichetta. */
data class TileSpec(
    val emoji: String,
    val label: String,
    val action: Action,
)

/** Riga di tile che occupa lo spazio rimanente del widget. */
@Composable
fun ColumnScope.ActionRow(tiles: List<TileSpec>) {
    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
        tiles.forEachIndexed { index, tile ->
            if (index > 0) Spacer(GlanceModifier.width(8.dp))
            ActionTile(tile)
        }
    }
}

@Composable
private fun RowScope.ActionTile(tile: TileSpec) {
    Box(
        modifier =
            GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
                .background(GlassFill)
                .cornerRadius(18.dp)
                .clickable(tile.action),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = tile.emoji, style = TextStyle(fontSize = 20.sp))
            Text(
                text = tile.label,
                style = TextStyle(color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }
    }
}

/** Azione primaria (sky): ✓ + etichetta, larghezza fissa. */
@Composable
fun RowScope.PrimaryTile(
    label: String,
    action: Action,
) {
    Box(
        modifier =
            GlanceModifier
                .width(104.dp)
                .fillMaxHeight()
                .background(BrandColors.Sky)
                .cornerRadius(22.dp)
                .clickable(action),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "✓", style = TextStyle(color = OnSky, fontSize = 20.sp, fontWeight = FontWeight.Bold))
            Text(text = label, style = TextStyle(color = OnSky, fontSize = 14.sp, fontWeight = FontWeight.Bold))
        }
    }
}

/** Chip countdown: sky normale, corallo se in ritardo. */
@Composable
fun CountdownChip(
    text: String,
    overdue: Boolean,
) {
    Box(
        modifier =
            GlanceModifier
                .background(if (overdue) WarningFill else ChipFill)
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style =
                TextStyle(
                    color = if (overdue) WarningText else ChipText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            maxLines = 1,
        )
    }
}

/** Colori di testo per le righe dose del Widget Terapia. */
object WidgetText {
    val primary = White
    val muted = WhiteMuted
    val overdue = WarningText
}

private fun openAppAction(context: Context): Action =
    actionStartActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

private fun configureAction(
    context: Context,
    appWidgetId: Int,
): Action =
    actionStartActivity(
        Intent(context, WidgetConfigActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            // data univoca: evita che i PendingIntent di istanze diverse collassino
            .setData("carezze://widget/config/$appWidgetId".toUri()),
    )
