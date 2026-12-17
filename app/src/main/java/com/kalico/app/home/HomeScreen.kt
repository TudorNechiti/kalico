package com.kalico.app.home

import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kalico.app.R
import com.kalico.app.care.CareEngine
import com.kalico.app.care.CareState
import com.kalico.app.care.Mood
import com.kalico.app.cats.CatPose
import com.kalico.app.cats.CatProfile
import com.kalico.app.cats.CatSprite
import com.kalico.app.cats.Cats
import com.kalico.app.home.RoomLayout.toPx
import com.kalico.app.home.RoomLayout.touchable
import com.kalico.app.memories.Memory
import com.kalico.app.ui.DashedLine
import com.kalico.app.ui.KIcon
import com.kalico.app.ui.KalicoIcon
import com.kalico.app.ui.NeedRing
import com.kalico.app.ui.RaisedButton
import com.kalico.app.ui.drawIcon
import com.kalico.app.ui.inkCard
import com.kalico.app.ui.inkOval
import com.kalico.app.ui.inkRect
import com.kalico.app.ui.rememberFittingStyle
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Kalico
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

enum class Tool(val icon: KIcon, @StringRes val label: Int, @StringRes val hint: Int) {
    PET(KIcon.HAND, R.string.tool_pet, R.string.hint_pet),
    FOOD(KIcon.BOWL, R.string.tool_food, R.string.hint_food),
    CLEAN(KIcon.SPONGE, R.string.tool_clean, R.string.hint_clean),
    PLAY(KIcon.YARN, R.string.tool_play, R.string.hint_play),
}

/** A cat walking around the room. Positions are fractions of the room width. */
private class CatActor(val profile: CatProfile, startX: Float) {
    var x by mutableFloatStateOf(startX)
    var facingRight by mutableStateOf(Random.nextBoolean())
    var moving by mutableStateOf(false)
    var override by mutableStateOf<CatPose?>(null)
    private var overrideUntil = 0L
    /** Where the cat is heading (or sitting). */
    var target = startX
        private set
    private var restUntil = SystemClock.uptimeMillis() + Random.nextLong(1000, 4000)
    var petCooldownUntil = 0L
    var playCooldownUntil = 0L
    var brushDistance = 0f

    fun show(pose: CatPose, millis: Long, now: Long) {
        override = pose
        overrideUntil = now + millis
        moving = false
    }

    /** Moves the cat a little. Returns true when it pounces on the yarn. */
    fun step(dt: Float, now: Long, sleeping: Boolean, chaseX: Float?, yarnMoving: Boolean, otherTarget: Float): Boolean {
        if (override != null && now >= overrideUntil) override = null
        if (override != null || sleeping) {
            moving = false
            return false
        }
        val goal: Float
        val speed: Float
        if (chaseX != null) {
            goal = chaseX.coerceIn(RoomLayout.CAT_MIN_X - 0.08f, RoomLayout.CAT_MAX_X + 0.08f)
            speed = 0.45f
        } else {
            if (!moving && now >= restUntil) {
                // Pick a spot that isn't where the other cat is, so they don't sit on top of each other.
                var spot: Float
                var tries = 0
                do {
                    spot = RoomLayout.CAT_MIN_X + Random.nextFloat() * (RoomLayout.CAT_MAX_X - RoomLayout.CAT_MIN_X)
                } while (abs(spot - otherTarget) < MIN_GAP && ++tries < 8)
                if (abs(spot - otherTarget) < MIN_GAP) {
                    restUntil = now + 1500
                    return false
                }
                target = spot
                moving = true
            }
            if (!moving) return false
            goal = target
            speed = 0.10f
        }
        val dx = goal - x
        if (abs(dx) < 0.012f) {
            if (moving && chaseX == null) restUntil = now + Random.nextLong(2500, 8000)
            moving = false
            if (chaseX != null && yarnMoving && now >= playCooldownUntil) {
                playCooldownUntil = now + 1400
                return true
            }
            return false
        }
        moving = true
        facingRight = dx > 0
        x += sign(dx) * min(abs(dx), speed * dt)
        return false
    }
}

private const val MIN_GAP = 0.26f

private class Particle(val icon: KIcon, val x: Float, val y: Float, val born: Long, val life: Long = 1300)

@Composable
fun HomeScreen(frameMemory: Memory?, onOpenMemory: (Memory) -> Unit, vm: HomeViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.flush() }

    var tool by remember { mutableStateOf(Tool.PET) }
    val care = state ?: return

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // On short screens everything around the room gets tighter, so the cats keep their space.
        val compact = maxHeight < 600.dp
        val hints = Tool.entries.map { stringResource(it.hint) } + stringResource(R.string.hint_night)
        val hintStyle = rememberFittingStyle(hints, MaterialTheme.typography.bodyMedium, maxWidth - 40.dp, maxLines = 2)

        val line = Kalico.colors.line

        Column(Modifier.fillMaxSize()) {
            NeedsHeader(care, compact)
            Room(
                care = care,
                tool = tool,
                frameMemory = frameMemory,
                onOpenMemory = onOpenMemory,
                vm = vm,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .drawWithContent {
                        drawContent()
                        inkOutline(line, 24.dp)
                    },
            )
            Text(
                text = if (care.lampOn) hints[tool.ordinal] else hints.last(),
                style = hintStyle,
                color = Kalico.colors.textSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 8.dp),
            )
            ToolTray(selected = tool, onSelect = { tool = it }, compact = compact)
        }
    }
}

@Composable
private fun Room(
    care: CareState,
    tool: Tool,
    frameMemory: Memory?,
    onOpenMemory: (Memory) -> Unit,
    vm: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val actors = remember { listOf(CatActor(Cats.kali, 0.30f), CatActor(Cats.mitura, 0.62f)) }
    val particles = remember { mutableStateListOf<Particle>() }
    val clock = remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    var yarn by remember { mutableStateOf<Offset?>(null) }
    var yarnMovedAt by remember { mutableLongStateOf(0L) }
    var bowl by remember { mutableStateOf<Offset?>(null) }
    var sponge by remember { mutableStateOf<Offset?>(null) }
    val night = Kalico.colors.night
    var badgeHeight by remember { mutableFloatStateOf(0f) }

    val currentCare by rememberUpdatedState(care)
    val currentTool by rememberUpdatedState(tool)
    val currentFrame by rememberUpdatedState(frameMemory)

    LaunchedEffect(tool) {
        yarn = null
        bowl = null
        sponge = null
    }

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val roomSize = with(density) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val catDp = min(maxWidth.value * 0.34f, maxHeight.value * 0.46f).dp
        val catPx = with(density) { catDp.toPx() }
        val catTop = RoomLayout.CAT_BOTTOM * roomSize.height - catPx
        val strokePx = with(density) { 48.dp.toPx() }
        val touchPx = with(density) { 56.dp.toPx() }
        val lampMinTop = badgeHeight + with(density) { 18.dp.toPx() } // below the hearts badge
        val currentLampMinTop by rememberUpdatedState(lampMinTop)

        fun catAt(p: Offset): CatActor? = actors
            .filter { abs(p.x - it.x * roomSize.width) < catPx * 0.4f && p.y in (catTop + catPx * 0.05f)..(catTop + catPx) }
            .minByOrNull { abs(p.x - it.x * roomSize.width) }

        fun spawn(icon: KIcon, at: Offset) {
            particles += Particle(icon, at.x, at.y, SystemClock.uptimeMillis())
        }

        fun catHead(a: CatActor) = Offset(a.x * roomSize.width, catTop + catPx * 0.2f)

        fun pet(a: CatActor, at: Offset) {
            val now = SystemClock.uptimeMillis()
            if (now < a.petCooldownUntil) return
            a.petCooldownUntil = now + 650
            vm.pet(a.profile.id)
            spawn(KIcon.HEART, at)
            if (!CareEngine.isSleeping(currentCare, a.profile.id)) a.show(CatPose.HAPPY, 1200, now)
        }

        // Animation loop: walks the cats and fades the floating hearts.
        LaunchedEffect(roomSize) {
            var last = 0L
            while (true) {
                withFrameNanos { nanos ->
                    val dt = if (last == 0L) 0f else ((nanos - last) / 1e9f).coerceAtMost(0.1f)
                    last = nanos
                    val now = SystemClock.uptimeMillis()
                    clock.longValue = now
                    val chase = yarn?.x?.div(roomSize.width)
                    actors.forEachIndexed { i, a ->
                        val sleeping = CareEngine.isSleeping(currentCare, a.profile.id)
                        // The two cats chase slightly different spots so they don't overlap.
                        val myChase = chase?.plus(if (i == 0) -0.11f else 0.11f)
                        val other = actors[1 - i]
                        val pounced = a.step(dt, now, sleeping, myChase, now - yarnMovedAt < 700, other.target)
                        if (pounced) {
                            vm.play(a.profile.id)
                            a.show(CatPose.HAPPY, 700, now)
                            spawn(KIcon.HEART, catHead(a))
                        }
                    }
                    particles.removeAll { now - it.born > it.life }
                }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(roomSize, catPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        var pos = down.position
                        var travelled = 0f
                        when (currentTool) {
                            Tool.FOOD -> bowl = pos
                            Tool.PLAY -> { yarn = pos; yarnMovedAt = SystemClock.uptimeMillis() }
                            Tool.CLEAN -> sponge = pos
                            Tool.PET -> Unit
                        }
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val delta = change.position - pos
                            travelled += delta.getDistance()
                            pos = change.position
                            change.consume()
                            when (currentTool) {
                                Tool.FOOD -> bowl = pos
                                Tool.PLAY -> { yarn = pos; yarnMovedAt = SystemClock.uptimeMillis() }
                                Tool.CLEAN -> {
                                    sponge = pos
                                    catAt(pos)?.let { a ->
                                        a.brushDistance += delta.getDistance()
                                        if (a.brushDistance >= strokePx) {
                                            a.brushDistance = 0f
                                            vm.brush(a.profile.id)
                                            spawn(KIcon.SPARKLE, pos)
                                            if (!CareEngine.isSleeping(currentCare, a.profile.id)) {
                                                a.show(CatPose.HAPPY, 900, SystemClock.uptimeMillis())
                                            }
                                        }
                                    }
                                }
                                Tool.PET -> catAt(pos)?.let { pet(it, pos) }
                            }
                        }

                        val isTap = travelled < viewConfiguration.touchSlop
                        val litterRect = RoomLayout.litter.toPx(roomSize).touchable(touchPx)
                        val lampRect = RoomLayout.lampRect(roomSize, currentLampMinTop)
                        val frameRect = RoomLayout.frameRect(roomSize).touchable(touchPx)
                        when {
                            isTap && litterRect.contains(pos) -> {
                                if (currentCare.litter >= 1f) {
                                    vm.cleanLitter()
                                    spawn(KIcon.SPARKLE, litterRect.center)
                                    spawn(KIcon.SPARKLE, litterRect.topCenter)
                                }
                            }
                            isTap && lampRect.contains(pos) && pos.y < lampRect.top + maxOf(lampRect.height * 0.4f, touchPx) ->
                                vm.toggleLamp()
                            isTap && frameRect.contains(pos) -> currentFrame?.let(onOpenMemory)
                            currentTool == Tool.FOOD -> catAt(pos)?.let { a ->
                                vm.feed(a.profile.id)
                                a.show(CatPose.EAT, 2600, SystemClock.uptimeMillis())
                                spawn(KIcon.HEART, catHead(a))
                            }
                            currentTool == Tool.PET && isTap -> catAt(pos)?.let { pet(it, pos) }
                            else -> Unit
                        }
                        bowl = null
                        sponge = null
                        if (currentTool == Tool.PLAY) yarn = null
                    }
                },
        ) {
            RoomBackground(night = night, litter = care.litter, wallTop = lampMinTop, modifier = Modifier.fillMaxSize())

            // A photo from the memories in the frame on the wall.
            val photo = RoomLayout.photoRect(roomSize)
            with(density) {
                Box(
                    Modifier
                        .offset { IntOffset(photo.left.roundToInt(), photo.top.roundToInt()) }
                        .size(photo.width.toDp(), photo.height.toDp()),
                    contentAlignment = Alignment.Center,
                ) {
                    if (frameMemory != null) {
                        AsyncImage(
                            model = frameMemory.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        KalicoIcon(KIcon.PAW, 28.dp, ink = PawPrint)
                    }
                }
            }

            // The dark goes over the room but under the cats, so they stay visible while they sleep.
            if (night > 0f) NightLayer(night, wallTop = lampMinTop, modifier = Modifier.fillMaxSize())

            actors.forEachIndexed { i, a ->
                val needs = care.needsOf(a.profile.id)
                val sleeping = CareEngine.isSleeping(care, a.profile.id)
                val pose = a.override ?: when {
                    sleeping -> CatPose.SLEEP
                    a.moving -> CatPose.WALK
                    else -> CatPose.SIT
                }
                CatSprite(
                    profile = a.profile,
                    pose = pose,
                    facingRight = a.facingRight,
                    seed = i,
                    night = night,
                    modifier = Modifier
                        .offset { IntOffset((a.x * roomSize.width - catPx / 2).roundToInt(), catTop.roundToInt()) }
                        .size(catDp)
                        .semantics { contentDescription = a.profile.name },
                )
                val wish = when {
                    a.override != null || sleeping -> null
                    else -> when (CareEngine.mood(needs)) {
                        Mood.WANTS_FOOD -> KIcon.BOWL
                        Mood.WANTS_CLEAN -> KIcon.SPONGE
                        Mood.WANTS_PLAY -> KIcon.YARN
                        Mood.SLEEPY -> KIcon.MOON
                        Mood.HAPPY, Mood.CONTENT -> null
                    }
                }
                val catTopLeft = { Offset(a.x * roomSize.width - catPx / 2, catTop) }
                if (wish != null) ThoughtBubble(wish, catPx, clock, catTopLeft)
                if (pose == CatPose.SLEEP) SleepingZs(a.facingRight, catPx, night, clock, catTopLeft)
            }

            // What you're holding.
            val rest = Offset(
                roomSize.width * 0.5f,
                min(roomSize.height * 0.95f, roomSize.height - with(density) { 28.dp.toPx() }),
            )
            if (tool == Tool.FOOD) Held(KIcon.BOWL, 52.dp, bowl ?: rest)
            if (tool == Tool.PLAY) Held(KIcon.YARN, 46.dp, yarn ?: rest)
            sponge?.let { Held(KIcon.SPONGE, 46.dp, it) }

            ParticleLayer(particles, clock)

            HeartsBadge(
                care.hearts,
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .onSizeChanged { badgeHeight = it.height.toFloat() },
            )
        }
    }
}

private val PawPrint = Color(0xFFC9BFAA)

private fun DrawScope.inkOutline(color: Color, corner: Dp) {
    val s = 2.dp.toPx()
    drawRoundRect(color, Offset(s / 2, s / 2), Size(size.width - s, size.height - s), CornerRadius(corner.toPx() - s / 2), style = Stroke(s))
}

@Composable
private fun Held(icon: KIcon, size: Dp, at: Offset) {
    KalicoIcon(
        icon,
        size,
        Modifier.offset { IntOffset((at.x - size.toPx() / 2).roundToInt(), (at.y - size.toPx() / 2).roundToInt()) },
    )
}

/** What a cat would like, in a bubble above its head. [catTopLeft] and [catPx] say where the cat is and how big. */
@Composable
private fun ThoughtBubble(icon: KIcon, catPx: Float, clock: MutableLongState, catTopLeft: () -> Offset) {
    val colors = Kalico.colors
    Canvas(Modifier.fillMaxSize()) {
        val at = catTopLeft()
        val bob = sin(clock.longValue / 450f) * 2.dp.toPx()
        val r = 24.dp.toPx()
        val stroke = 2.dp.toPx()
        val neck = Offset(at.x + catPx * 0.70f, at.y - catPx * 0.04f)
        val center = Offset(
            (at.x + catPx * 0.89f).coerceAtMost(size.width - r - stroke * 2),
            (at.y - catPx * 0.37f).coerceAtLeast(r + stroke * 2) + bob,
        )
        inkOval(colors.card, neck.x, neck.y, 3.dp.toPx(), 3.dp.toPx(), 1.5.dp.toPx(), colors.line)
        inkOval(colors.card, neck.x + 7.dp.toPx(), neck.y - 10.dp.toPx(), 5.dp.toPx(), 5.dp.toPx(), 1.5.dp.toPx(), colors.line)
        inkOval(colors.card, center.x, center.y, r, r, stroke, colors.line)
        val side = 30.dp.toPx()
        drawIcon(icon, colors.iconInk, colors.card, center - Offset(side / 2, side / 2), side)
    }
}

/** Three letters z that drift up from a sleeping cat, the last one the biggest. */
@Composable
private fun SleepingZs(facingRight: Boolean, catPx: Float, night: Float, clock: MutableLongState, catTopLeft: () -> Offset) {
    val color = lerp(Ink, Color(0xFFF3EBDD), night)
    val style = MaterialTheme.typography.titleLarge
    val density = LocalDensity.current
    // The head is on the left, or on the right when the cat is mirrored.
    val side = if (facingRight) -1 else 1
    listOf(Triple(-0.02f, 0.40f, 0.15f), Triple(0.08f, 0.26f, 0.19f), Triple(0.21f, 0.09f, 0.25f)).forEachIndexed { i, (dx, dy, size) ->
        val fontSize = with(density) { (catPx * size).toSp() }
        Text(
            "z",
            style = style.copy(fontSize = fontSize, lineHeight = fontSize),
            color = color,
            modifier = Modifier
                .offset {
                    val at = catTopLeft()
                    val bob = sin(clock.longValue / 700f + i) * 2.dp.toPx()
                    val half = catPx * size * 0.28f
                    IntOffset((at.x + catPx * (0.5f + side * dx) - half).roundToInt(), (at.y + catPx * (dy - size * 0.6f) + bob).roundToInt())
                }
                .clearAndSetSemantics { },
        )
    }
}

@Composable
private fun ParticleLayer(particles: List<Particle>, clock: MutableLongState) {
    val rise = with(LocalDensity.current) { 90.dp.toPx() }
    val half = with(LocalDensity.current) { 14.dp.roundToPx() }
    particles.forEach { p ->
        KalicoIcon(
            p.icon,
            28.dp,
            Modifier
                .offset { IntOffset(p.x.roundToInt() - half, p.y.roundToInt() - half) }
                .graphicsLayer {
                    val age = ((clock.longValue - p.born) / p.life.toFloat()).coerceIn(0f, 1f)
                    translationY = -rise * age
                    alpha = 1f - age * age
                    scaleX = 0.8f + age * 0.5f
                    scaleY = scaleX
                },
        )
    }
}

@Composable
private fun HeartsBadge(hearts: Int, modifier: Modifier = Modifier) {
    val colors = Kalico.colors
    val description = stringResource(R.string.hearts_description, hearts)
    // The badge pops a little each time a heart is earned.
    val pop = remember { Animatable(1f) }
    var shown by remember { mutableIntStateOf(hearts) }
    LaunchedEffect(hearts) {
        if (hearts > shown) {
            shown = hearts
            pop.animateTo(1.12f, tween(80))
        }
        pop.animateTo(1f, tween(120))
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
                transformOrigin = TransformOrigin(0f, 0f)
            }
            .drawBehind {
                val s = 2.dp.toPx()
                val edge = 3.dp.toPx()
                val h = size.height - edge
                drawRoundRect(colors.line, Offset(0f, edge), Size(size.width, h), CornerRadius(h / 2))
                inkRect(colors.card, s / 2, s / 2, size.width - s, h - s, h / 2, s, colors.line)
            }
            .padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 9.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        KalicoIcon(KIcon.HEART, 24.dp)
        Spacer(Modifier.width(5.dp))
        Text("$hearts", style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp), color = colors.text)
    }
}

@Composable
private fun NeedsHeader(care: CareState, compact: Boolean) {
    val colors = Kalico.colors
    val ring = if (compact) 36.dp else 44.dp
    val gap = 8.dp
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (compact) 5.dp else 8.dp)
            .inkCard(colors.card, colors.line)
            .padding(start = 16.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
    ) {
        val nameStyle = rememberFittingStyle(
            Cats.all.map { it.name },
            MaterialTheme.typography.titleMedium,
            (maxWidth - ring * 4 - gap * 4).coerceAtMost(100.dp),
        )
        Column {
            Cats.all.forEachIndexed { i, cat ->
                if (i > 0) DashedLine(Modifier.fillMaxWidth().padding(vertical = 1.dp), colors.line.copy(alpha = 0.55f))
                val n = care.needsOf(cat.id)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Text(cat.name, style = nameStyle, color = colors.text, maxLines = 1, modifier = Modifier.weight(1f))
                    NeedRing(KIcon.BOWL, stringResource(R.string.need_food), n.food, ring)
                    NeedRing(KIcon.SPONGE, stringResource(R.string.need_clean), n.clean, ring)
                    NeedRing(KIcon.YARN, stringResource(R.string.need_play), n.play, ring)
                    NeedRing(KIcon.MOON, stringResource(R.string.need_energy), n.energy, ring)
                }
            }
        }
    }
}

@Composable
private fun ToolTray(selected: Tool, onSelect: (Tool) -> Unit, compact: Boolean) {
    val colors = Kalico.colors
    val gap = 8.dp
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = if (compact) 5.dp else 8.dp),
    ) {
        val labels = Tool.entries.map { stringResource(it.label) }
        val buttonWidth = (maxWidth - gap * (labels.size - 1)) / labels.size
        val bold = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        val labelStyle = rememberFittingStyle(labels, bold, buttonWidth - 8.dp)
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.selectableGroup(),
        ) {
            Tool.entries.forEachIndexed { i, t ->
                val chosen = t == selected
                RaisedButton(
                    onClick = { onSelect(t) },
                    selected = chosen,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (compact) 68.dp else 84.dp),
                ) {
                    val ink = if (chosen) colors.onSelected else colors.iconInk
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KalicoIcon(t.icon, if (compact) 28.dp else 36.dp, ink = ink)
                        Text(
                            labels[i],
                            style = if (chosen) labelStyle else labelStyle.copy(fontWeight = FontWeight.SemiBold),
                            color = if (chosen) colors.onSelected else colors.text,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
