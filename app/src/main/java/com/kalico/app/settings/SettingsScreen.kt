package com.kalico.app.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.kalico.app.R
import com.kalico.app.cats.CatPose
import com.kalico.app.cats.CatSprite
import com.kalico.app.cats.Cats
import com.kalico.app.ui.KIcon
import com.kalico.app.ui.KalicoIcon
import com.kalico.app.ui.RaisedButton
import com.kalico.app.ui.dashedBorder
import com.kalico.app.ui.drawRug
import com.kalico.app.ui.inkOval
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Kalico
import com.kalico.app.ui.theme.Paper

@Composable
fun SettingsScreen() {
    val colors = Kalico.colors
    // "" means follow the phone's language.
    var language by remember { mutableStateOf(AppCompatDelegate.getApplicationLocales().toLanguageTags()) }
    val options = listOf(
        "" to stringResource(R.string.lang_system),
        "ro" to stringResource(R.string.lang_ro),
        "en" to stringResource(R.string.lang_en),
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium, color = colors.text)
        Text(
            stringResource(R.string.settings_language),
            style = MaterialTheme.typography.titleSmall,
            color = colors.text,
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.selectableGroup()) {
            options.forEach { (tag, label) ->
                LanguageRow(label, selected = language == tag) {
                    language = tag
                    // The app restarts its screen in the chosen language.
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                }
            }
        }
        Dedication(Modifier.padding(top = 36.dp))
    }
}

@Composable
private fun LanguageRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = Kalico.colors
    RaisedButton(
        onClick = onClick,
        selected = selected,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
        ) {
            Canvas(Modifier.size(28.dp)) {
                val c = size.width / 2
                inkOval(Paper, c, c, c - 1.dp.toPx(), c - 1.dp.toPx(), 2.dp.toPx())
                if (selected) drawCircle(Ink, 6.5.dp.toPx())
            }
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) colors.onSelected else colors.text,
            )
        }
    }
}

/** Both cats on their rug, and who the app was made for. */
@Composable
private fun Dedication(modifier: Modifier = Modifier) {
    val colors = Kalico.colors
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        KalicoIcon(KIcon.HEART, 28.dp)
        Box(Modifier.size(248.dp, 142.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val u = 1.dp.toPx()
                drawRug(124 * u, 121 * u, 123 * u, 20 * u, u, bands = 2)
            }
            CatSprite(
                Cats.kali, CatPose.SIT, facingRight = false, seed = 0, night = colors.night,
                modifier = Modifier.padding(start = 6.dp).size(128.dp),
            )
            CatSprite(
                Cats.mitura, CatPose.SIT, facingRight = true, seed = 1, night = colors.night,
                modifier = Modifier.padding(start = 114.dp).size(128.dp),
            )
        }
        Text(
            stringResource(R.string.settings_about),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.text,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 22.dp)
                .dashedBorder(colors.line)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}
