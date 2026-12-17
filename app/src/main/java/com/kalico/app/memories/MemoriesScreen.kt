package com.kalico.app.memories

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kalico.app.R
import com.kalico.app.cats.CatId
import com.kalico.app.cats.CatPose
import com.kalico.app.cats.CatSprite
import com.kalico.app.cats.Cats
import com.kalico.app.ui.DashedLine
import com.kalico.app.ui.KIcon
import com.kalico.app.ui.KalicoIcon
import com.kalico.app.ui.RaisedButton
import com.kalico.app.ui.dashedBorder
import com.kalico.app.ui.drawRug
import com.kalico.app.ui.inkCard
import com.kalico.app.ui.inkRect
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Kalico
import com.kalico.app.ui.theme.Paper
import kotlinx.coroutines.launch

private sealed interface GridEntry {
    data class Header(val year: Int) : GridEntry
    data class Photo(val memory: Memory, val index: Int) : GridEntry
}

@Composable
fun currentLanguage(): String = LocalConfiguration.current.locales[0].language

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoriesScreen(memories: List<Memory>, onOpen: (photos: List<Memory>, index: Int) -> Unit) {
    var filter by remember { mutableStateOf<CatId?>(null) }
    val shown = remember(memories, filter) { memories.filter { it.shows(filter) } }
    val entries = remember(shown) {
        buildList {
            shown.groupBy { it.year }.forEach { (year, list) ->
                add(GridEntry.Header(year))
                list.forEach { m -> add(GridEntry.Photo(m, shown.indexOf(m))) }
            }
        }
    }
    val years = remember(entries) { entries.filterIsInstance<GridEntry.Header>().map { it.year } }
    val gridState = rememberLazyGridState()
    val yearsState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val currentYear by remember(entries) {
        derivedStateOf {
            entries.take(gridState.firstVisibleItemIndex + 1).filterIsInstance<GridEntry.Header>().lastOrNull()?.year
        }
    }
    LaunchedEffect(currentYear) {
        val i = years.indexOf(currentYear)
        if (i >= 0) yearsState.animateScrollToItem((i - 1).coerceAtLeast(0))
    }

    val colors = Kalico.colors
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.memories_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.text,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
        )
        if (memories.isEmpty()) {
            EmptyMemories()
            return@Column
        }

        // Wraps onto a second line when large text makes the buttons too wide.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, top = 12.dp)
                .selectableGroup(),
        ) {
            FilterButton(stringResource(R.string.filter_both), filter == null) { filter = null }
            Cats.all.forEach { cat -> FilterButton(cat.name, filter == cat.id) { filter = cat.id } }
        }

        if (shown.isEmpty()) {
            EmptyMemories()
            return@Column
        }

        // The year strip: a little timeline to jump through the years.
        LazyRow(
            state = yearsState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp),
        ) {
            itemsIndexed(years) { _, year ->
                YearButton(year, selected = year == currentYear) {
                    val target = entries.indexOfFirst { it is GridEntry.Header && it.year == year }
                    scope.launch { gridState.animateScrollToItem(target) }
                }
            }
        }

        val language = currentLanguage()
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            entries.forEach { entry ->
                when (entry) {
                    is GridEntry.Header -> item(key = "y${entry.year}", span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(entry.year.toString(), style = MaterialTheme.typography.titleLarge, color = colors.text)
                            DashedLine(Modifier.weight(1f))
                        }
                    }
                    is GridEntry.Photo -> item(key = entry.memory.file) {
                        PhotoPrint(
                            memory = entry.memory,
                            caption = entry.memory.caption(language),
                            index = entry.index,
                            onClick = { onOpen(shown, entry.index) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = Kalico.colors
    RaisedButton(
        onClick = onClick,
        selected = selected,
        corner = 28.dp,
        edge = 3.dp,
        modifier = Modifier.heightIn(min = 59.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = if (selected) 12.dp else 16.dp, end = 16.dp),
        ) {
            if (selected) {
                KalicoIcon(KIcon.CHECK, 22.dp, ink = colors.onSelected)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) colors.onSelected else colors.text,
            )
        }
    }
}

/** A year pill. The drawing is 44 dp high, the part you can touch is 56 dp. */
@Composable
private fun YearButton(year: Int, selected: Boolean, onClick: () -> Unit) {
    val colors = Kalico.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .selectable(selected, remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = onClick)
            .heightIn(min = 56.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .inkCard(
                    if (selected) colors.selected else colors.card,
                    colors.line,
                    corner = 50.dp,
                    stroke = if (selected) 2.5.dp else 2.dp,
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                year.toString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) colors.onSelected else colors.text,
            )
        }
    }
}

private val Tapes = listOf(Color(0xFFF2C45A), Color(0xFFD9574A), Color(0xFF8FB58F), Color(0xFFF2C45A))
private val Tilts = listOf(-1.5f, 1.2f, 1f, -1.8f)

/** A paper print, stuck to the page with a strip of tape. [index] decides its tilt and tape, so they never change. */
@Composable
private fun PhotoPrint(memory: Memory, caption: String, index: Int, onClick: () -> Unit) {
    val tilt = Tilts[index % Tilts.size]
    Box(
        Modifier
            .graphicsLayer { rotationZ = tilt }
            .clickable(onClick = onClick),
    ) {
        PrintPaper(Modifier.fillMaxWidth()) {
            AsyncImage(
                model = memory.uri,
                contentDescription = caption.ifBlank { null },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFE4DCCB)),
            )
            if (caption.isNotBlank()) {
                Text(
                    caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }
        Tape(Tapes[index % Tapes.size], -tilt * 3, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun PrintPaper(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .drawBehind {
                val s = 2.dp.toPx()
                drawRoundRect(Ink.copy(alpha = 0.2f), Offset(3.dp.toPx(), 4.dp.toPx()), size, CornerRadius(3.dp.toPx()))
                inkRect(Paper, s / 2, s / 2, size.width - s, size.height - s, 3.dp.toPx(), s)
            }
            .padding(7.dp),
        content = content,
    )
}

@Composable
private fun Tape(color: Color, angle: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .offset(y = (-7).dp)
            .graphicsLayer { rotationZ = angle }
            .size(44.dp, 14.dp)
            .background(color.copy(alpha = 0.9f)),
    )
}

/** An empty print waiting for its photo, with Mitura asleep beside it. */
@Composable
private fun EmptyMemories() {
    val colors = Kalico.colors
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            Box(Modifier.graphicsLayer { rotationZ = -4f }) {
                PrintPaper {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(126.dp)
                            .dashedBorder(Ink.copy(alpha = 0.6f), corner = 4.dp),
                    ) {
                        KalicoIcon(KIcon.PAW, 56.dp, ink = Color(0xFFC9BFAA))
                    }
                }
                Tape(Tapes[0], 3f, Modifier.align(Alignment.TopCenter))
            }
            Box(Modifier.size(212.dp, 136.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val u = 1.dp.toPx()
                    drawRug(106 * u, 117 * u, 104 * u, 17 * u, u, bands = 1)
                }
                CatSprite(
                    Cats.mitura,
                    CatPose.SLEEP,
                    facingRight = false,
                    modifier = Modifier.padding(start = 36.dp).size(130.dp),
                    night = colors.night,
                )
                Zs(Modifier.align(Alignment.TopEnd).padding(end = 22.dp, top = 14.dp))
            }
            Text(
                stringResource(R.string.memories_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                stringResource(R.string.memories_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun Zs(modifier: Modifier = Modifier) {
    Box(modifier.size(38.dp, 46.dp).clearAndSetSemantics { }) {
        val density = LocalDensity.current
        listOf(Triple(18.dp, 0.dp, 22.dp), Triple(26.dp, 14.dp, 0.dp)).forEach { (size, x, y) ->
            val fontSize = with(density) { size.toSp() }
            Text(
                "z",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = fontSize, lineHeight = fontSize),
                color = Kalico.colors.text,
                modifier = Modifier.offset(x, y),
            )
        }
    }
}

/**
 * Full-screen photos: swipe left/right, pinch or double-tap to zoom.
 * Drawn over the whole app (not a Dialog, which gets cut off in edge-to-edge apps).
 */
@Composable
fun PhotoViewer(memories: List<Memory>, start: Int, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    val pager = rememberPagerState(initialPage = start) { memories.size }
    val language = currentLanguage()
    Box(
        Modifier
            .fillMaxSize()
            .background(ViewerBackground)
            // Swallow touches so nothing behind the viewer reacts.
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            ZoomableImage(memories[page])
        }
        val memory = memories[pager.currentPage]
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(ViewerPanel.copy(alpha = 0.85f))
                .navigationBarsPadding()
                .padding(20.dp),
        ) {
            Text(memory.year.toString(), color = Paper, style = MaterialTheme.typography.titleLarge)
            val caption = memory.caption(language)
            if (caption.isNotBlank()) {
                Text(caption, color = Paper, style = MaterialTheme.typography.bodyLarge)
            }
        }
        RaisedButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp)
                .heightIn(min = 60.dp),
        ) {
            Text(
                stringResource(R.string.close),
                style = MaterialTheme.typography.labelLarge,
                color = Kalico.colors.text,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

private val ViewerBackground = Color(0xFF1B2140)
private val ViewerPanel = Color(0xFF262D52)

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ZoomableImage(memory: Memory) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transform = rememberTransformableState { zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        offset = if (scale == 1f) Offset.Zero else offset + pan
    }
    AsyncImage(
        model = memory.uri,
        contentDescription = memory.caption(currentLanguage()).ifBlank { null },
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    if (scale > 1f) {
                        scale = 1f
                        offset = Offset.Zero
                    } else {
                        scale = 2.5f
                    }
                })
            }
            // Only take over one-finger drags when zoomed in, so swiping still changes photos.
            .transformable(transform, canPan = { scale > 1f })
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
    )
}
