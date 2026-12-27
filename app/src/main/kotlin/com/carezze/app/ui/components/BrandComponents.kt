package com.fpculcasi.carezze.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.BrandTheme
import com.fpculcasi.carezze.ui.theme.BrandType
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.LocalDarkTheme
import com.fpculcasi.carezze.ui.theme.PersonColorPalette
import com.fpculcasi.carezze.ui.theme.rememberBrandGradient

/** Cerchio colorato con l'iniziale della Persona. */
@Composable
fun PersonAvatar(
    initial: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Box(modifier.size(size).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(
            text = initial.take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp,
        )
    }
}

/** Barra a segmenti + etichetta "PASSO X DI Y". */
@Composable
fun StepIndicator(
    step: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (index < step) BrandColors.Sky else MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
        Text(
            text = stringResource(R.string.step_indicator, step, total).uppercase(),
            color = BrandColors.Sky,
            style = BrandType.KindLabel.copy(fontSize = 11.sp),
        )
    }
}

/** Card selezionabile (radio): bordo e fondo sky quando selezionata. */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: @Composable () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val muted = if (dark) BrandColors.OutlineMutedDark else BrandColors.OutlineMutedLight
    val container =
        when {
            selected && dark -> BrandColors.SkyContainerDark
            selected -> BrandColors.SkyContainerLight
            dark -> BrandColors.TonalSurfaceDark
            else -> BrandColors.TonalSurfaceLight
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(BrandShapes.SelectableCard)
                .background(container)
                .border(2.dp, if (selected) BrandColors.Sky else Color.Transparent, BrandShapes.SelectableCard)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 12.sp, color = muted)
        }
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) BrandColors.Sky else Color.Transparent)
                .border(2.dp, if (selected) BrandColors.Sky else muted, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Contenitore con sfondo gradient (card 28dp), opzionalmente cliccabile. */
@Composable
fun BrandSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(BrandShapes.Card)
            .background(rememberBrandGradient())
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** Card con sfondo gradient: etichetta categoria (MAIUSCOLO, sky) + titolo, slot trailing e contenuto. */
@Composable
fun BrandCard(
    kind: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    BrandSurface(modifier, onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(kind.uppercase(), color = BrandTheme.colors.kind, style = BrandType.KindLabel)
                Text(title, color = BrandTheme.colors.onSurface, style = BrandType.Title)
            }
            trailing?.invoke()
        }
        content()
    }
}

/** Chip informativo sopra il gradient (sky, oppure corallo per avvisi). */
@Composable
fun BrandChip(
    text: String,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
) {
    Text(
        text = text,
        modifier =
            modifier
                .clip(BrandShapes.Pill)
                .background(if (warning) BrandTheme.colors.warningBackground else BrandTheme.colors.chipBackground)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        color = if (warning) BrandTheme.colors.warningText else BrandTheme.colors.chipText,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
    )
}

/** Pulsante circolare "glass" sopra il gradient. */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(BrandTheme.colors.glass)
            .clickable(onClickLabel = contentDescription, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** CTA a tutta larghezza, forma pill: navy in chiaro, sky in scuro. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dark = LocalDarkTheme.current
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = enabled,
        shape = BrandShapes.Pill,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (dark) BrandColors.Sky else BrandColors.Navy,
                contentColor = if (dark) BrandColors.OnSky else Color.White,
            ),
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BrandComponentsSample() {
    CarezzeTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StepIndicator(step = 1, total = 2)
            SelectableCard(selected = true, onClick = {}, title = "Luca", subtitle = "Luca Rossi") {
                PersonAvatar("L", PersonColorPalette[0])
            }
            SelectableCard(selected = false, onClick = {}, title = "Sofia") {
                PersonAvatar("S", PersonColorPalette[5])
            }
            BrandCard(kind = "Terapia", title = "Luca")
            PillButton("Avanti", onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BrandComponentsLightPreview() = BrandComponentsSample()

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BrandComponentsDarkPreview() = BrandComponentsSample()
