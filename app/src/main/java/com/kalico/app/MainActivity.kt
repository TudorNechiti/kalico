package com.kalico.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kalico.app.home.HomeScreen
import com.kalico.app.home.HomeViewModel
import com.kalico.app.memories.MemoriesScreen
import com.kalico.app.memories.Memory
import com.kalico.app.memories.PhotoViewer
import com.kalico.app.memories.rememberMemories
import com.kalico.app.settings.SettingsScreen
import com.kalico.app.ui.KIcon
import com.kalico.app.ui.KalicoIcon
import com.kalico.app.ui.inkCard
import com.kalico.app.ui.rememberFittingStyle
import com.kalico.app.ui.theme.Kalico
import com.kalico.app.ui.theme.KalicoTheme
import com.kalico.app.ui.theme.Paper

// AppCompatActivity (not ComponentActivity) so the in-app language switch works on older Android.
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            // The view model belongs to the activity, so this is the same one HomeScreen uses.
            val care by viewModel<HomeViewModel>().state.collectAsStateWithLifecycle()
            KalicoTheme(night = care?.lampOn?.not()) { KalicoApp() }
        }
    }
}

private enum class Tab(val icon: KIcon, @StringRes val label: Int) {
    HOME(KIcon.HOME, R.string.tab_home),
    MEMORIES(KIcon.PHOTO, R.string.tab_memories),
    SETTINGS(KIcon.GEAR, R.string.tab_settings),
}

@Composable
private fun KalicoApp() {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    val memories by rememberMemories()
    // A different photo hangs in the frame each time the app opens.
    val frameMemory = remember(memories) { memories.randomOrNull() }
    // Photos open full screen on top of everything: (photos, starting index).
    var viewer by remember { mutableStateOf<Pair<List<Memory>, Int>?>(null) }

    StatusBarIcons(light = viewer != null || Kalico.colors.night > 0.5f)

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Kalico.colors.paper,
            bottomBar = { TabBar(tab, onSelect = { tab = it }) },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    Tab.HOME -> HomeScreen(frameMemory = frameMemory, onOpenMemory = { viewer = listOf(it) to 0 })
                    Tab.MEMORIES -> MemoriesScreen(memories, onOpen = { photos, index -> viewer = photos to index })
                    Tab.SETTINGS -> SettingsScreen()
                }
            }
        }

        viewer?.let { (photos, index) ->
            PhotoViewer(photos, index, onDismiss = { viewer = null })
        }
    }
}

/** The clock and battery at the top of the screen: light on dark colours, dark on light ones. */
@Composable
private fun StatusBarIcons(light: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !light
            isAppearanceLightNavigationBars = !light
        }
    }
}

@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val colors = Kalico.colors
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .background(colors.card)
            .drawBehind {
                val s = 2.dp.toPx()
                drawLine(colors.line, Offset(0f, s / 2), Offset(size.width, s / 2), s)
            }
            .navigationBarsPadding(),
    ) {
        val labels = Tab.entries.map { stringResource(it.label) }
        val bold = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        val style = rememberFittingStyle(labels, bold, maxWidth / labels.size - 8.dp)
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            Tab.entries.forEachIndexed { i, t ->
                val chosen = t == selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .selectable(chosen, role = Role.Tab) { onSelect(t) }
                        .heightIn(min = 72.dp)
                        .padding(top = 8.dp, bottom = 6.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp, 32.dp)
                            .then(if (chosen) Modifier.inkCard(colors.selected, colors.line, corner = 16.dp) else Modifier),
                    ) {
                        KalicoIcon(
                            t.icon,
                            26.dp,
                            ink = if (chosen) colors.onSelected else colors.iconInk,
                            card = if (chosen) Paper else colors.card,
                        )
                    }
                    Text(
                        labels[i],
                        style = if (chosen) style else style.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.text,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
