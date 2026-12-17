# Kalico design: the geranium room

The whole app is one drawing. Flat shapes with an ink outline, from the cats to the buttons, set in a room with
geraniums in the window, a striped rug and a floor lamp. Lamp yellow always means "chosen". When the lamp goes
off, the whole app turns night blue with the room, not just the picture.

`mockup.html` (same folder) is the visual reference. All drawing coordinates can be copied from its SVG. Where this
file and the mockup disagree, this file wins. Features and care rules stay exactly as they are in the code.

**Not drawn in the mockup:** the WALK, EAT and HAPPY poses, the photo viewer, pressed states, and small or
large-text layouts. They are described below, so look at them on a phone before calling them done.

## Colours

| Token | Day | Night | Use |
|---|---|---|---|
| `paper` | `#F6F2E9` | `#1B2140` | screen background |
| `card` | `#FFFDF8` | `#262D52` | cards, buttons, navigation bar, hearts badge |
| `text` | `#2A2438` | `#F3EBDD` | text |
| `textSoft` | `#5C5468` | `#C3C7DD` | hints, secondary text |
| `line` | `#2A2438` | `#7B84B5` | outlines, button edge, dashed lines |
| `selected` | `#F2C45A` | `#F3E2A9` | chosen tool, tab, filter, year, language |
| `onSelected` | `#2A2438` | `#2A2438` | text and icons on `selected` |
| `iconInk` | `#2A2438` | `#F3EBDD` | icon outlines |
| `track` | `#E4DCCB` | `#3A4270` | empty part of a need ring |
| `needOk` | `#3F6B4A` | `#8CC79A` | need at 60 or more |
| `needMid` | `#A0690C` | `#E8B455` | need from `WANT_THRESHOLD` (45) to 60 |
| `needLow` | `#B93A2E` | `#F08A7A` | need below 45 |

Measured contrast: text at least 6.4:1 everywhere, rings at least 3:1 against both the card and the track.

**Room (fixed, the night veil darkens it):** wall `#C9DDD0`, wall pattern `#B2CCBD`, floor `#C99766`, planks `#A87745`,
baseboard `#EFE8D8`, rug `#EDE4D0` with bands `#B93A2E` and `#3F6B4A`, wood `#7A5234` and `#9A6A42`, pot `#C9713F`,
leaves `#3F6B4A`, flowers `#D9574A`, lampshade `#F2C45A` (off: `#B9AC93`), litter box `#6F8FA8` with rim `#8FAFC6`
and sand `#E8D9B5`, day sky `#9CCDE8` to `#DCEFF7`, night sky `#18224A` to `#3A4A80`.

**Icon fills:** red `#D9574A`, yellow `#F2C45A`, bubble `#DCEFF7`, skin `#F6D9B0`, kibble `#A87745`.

**Cats (from the two pictures in `pics/`; the mockup still shows the old placeholder coats):** Kali is a calico, white `#FBF3E4`
with patches in ginger `#DD8434` and dark `#43323A`. Mițura is a brown tabby, fur `#A37F60`, belly `#CBA983`, muzzle `#F4E7D5`,
paws `#B8956F`, stripes `#4F3A31`. Both have green eyes `#8FAE48`. The colours are in `CatProfile.kt`.

## Type

Two bundled variable fonts, both under the SIL Open Font License, both checked for ă â î ș ț and „ ”:

- **Fraunces** (about 360 KB): titles, cat names, years, the hearts number. Weight 700, `opsz` 28, `SOFT` 0, `WONK` 0.
- **Atkinson Hyperlegible Next** (about 115 KB): everything else. It is made for readers with low vision.

| Style | Font | Size / line | Used for |
|---|---|---|---|
| `headlineMedium` | Fraunces 700 | 30 / 36 sp | screen titles |
| `titleLarge` | Fraunces 700 | 26 / 32 sp | year headings, empty-state title |
| `titleMedium` | Fraunces 700 | 22 / 28 sp | cat names; hearts number at 20 sp |
| `titleSmall` | Atkinson 600 | 20 / 26 sp | "Limba" |
| `bodyLarge` | Atkinson 400 | 19 / 26 sp | settings rows, empty-state text, viewer captions |
| `bodyMedium` | Atkinson 400 | 17 / 23 sp | hints, photo captions |
| `labelLarge` | Atkinson 600, selected 700 | 17 / 22 sp | tools, tabs, filters |

Labels that must stay on one line use the existing `rememberFittingStyle` (`ui/Fitting.kt`).

## Shape and spacing

- Screen margin: 12 dp on Home, 20 dp on Memories and Settings. Gaps: 8 dp between buttons, 8 dp between blocks on Home.
- Corners: room 24, cards and buttons 18, filters and years fully round, photo prints 3.
- Outline: 2 dp `line`; 2.5 dp when selected. No blurred Material shadows anywhere.
- **Raised button:** a `line`-coloured copy of the shape 4 dp lower (3 dp for filters) makes a solid bottom edge.
- **Pressed or selected:** the face moves down onto that edge and the edge disappears. Selected also turns `selected`.
- Dashed line: 2 dp, 6 on and 5 off, round ends. Used between the cats, beside years and around the dedication.
- Touch targets are at least 56 x 56 dp, even where the drawing is smaller.

## Icons

One set on a 24 x 24 grid: 2 px outline in `iconInk`, round caps and joins, one or two flat fills. They replace every
emoji used as a picture. Copy the path data from the `i-*` symbols in the mockup. On `selected`, the ink is
`onSelected`. White fills in the tab icons become `card`, except on the selected tab, where they stay `#FFFDF8`.

| Icon | Drawing | Replaces |
|---|---|---|
| `hand` | open palm | 🤚 |
| `bowl` | red bowl, three kibbles | 🐟 (tool, need and bubble) |
| `sponge` | yellow sponge, three bubbles | 🧽 🛁 |
| `yarn` | red ball, three threads, loose end | 🧶 |
| `moon` | yellow crescent | ⚡ |
| `home`, `photo`, `gear` | house with red door, two photos, cogwheel | 🏠 📷 ⚙️ |
| `heart` | red heart | ❤️ 💕 💛 |
| `check` | tick, 3 px | new, on the selected filter |
| `paw` | solid paw print | 🐾 |
| `sparkle` | four-point star, `#F2C45A`, 14 dp: `M12 3l2.2 6.800L21 12l-6.800 2.200L12 21l-2.200-6.800L3 12l6.800-2.200z` | ✨ 🧹 |

A sleeping cat shows three letters "z" in Fraunces (17, 22, 28 sp, rising) instead of 💤. Feeding shows a heart instead
of 😋. Take the 💛 out of `settings_about` in both languages, because the heart is now drawn above the cats.

## Components

**Needs card** (Home, top; 336 x 104 dp). One card, one row per cat, dashed line between. Name on the left, then four
44 dp rings: food, clean, play, energy. Ring stroke 5 dp, starts at the top, fills clockwise. A 22 dp icon sits in the
middle. Colour comes from the thresholds above, so low is red *and* short, never colour alone. Keep the current spoken
description ("Mâncare 35%"). The name gets at most 100 dp and shrinks to fit.

**Hearts badge** (room, top left, 12 dp in; 40 dp high). Raised pill with heart icon and number. It grows with the number
and has that strip of wall to itself. It is drawn above the night veil.

**Room.** Same fractions as `RoomLayout`, with these changes so the badge never covers the window:
- `window` = `Rect(0.33, 0.164, 0.63, 0.454)`, `frame` = `Rect(0.72, 0.16, 0.92, 0.40)`.
- The window starts at least 10 dp below the badge (like `lampMinTop` today). In a short room it keeps its
  bottom edge and proportions and gets smaller.
- Curtain rod, striped curtain hems, a pot of geraniums on the sill, a nail and string above the frame, a pull cord on the lamp.
- The rug stays pale, so any coat stands out on it. Tap areas and the litter box's 0 to 3 lumps stay as they are.

**Cats.** Same 100 x 100 box. Every shape gets a 2.2 outline in `#2A2438`. The tail is two strokes: 12 in outline colour, then
7.6 in fur colour. SIT and SLEEP follow the mockup (`cat-sit`, `cat-sleep`). WALK, EAT and HAPPY use the sitting parts
with the movements already in `CatDrawing.kt`, and closed curved eyes for happy.

**Night room.** Draw in this order: room, photo in the frame, veil `#10183A` at 60 %, moonlight `#DDE6FF` at 10 %, the lit
window (sky, moon, stars, bars `#8D93B5`), cats, "z", hearts and sparkles, badge. The cats are **above** the veil: each
coat colour mixed 35 % towards `#10183A`, with the outline in moonlight `#AEB8E6`. Without this the dark parts of the coats disappear.
A cat that naps from low energy while the lamp is on keeps its day colours.

**Thought bubble.** 48 dp `card` circle with outline, 30 dp icon, two small circles leading to the cat.

**Tool buttons.** Four equal raised buttons, 12 dp margins, 8 dp gaps, 80 dp high, 36 dp icon above the label.
At 360 dp wide each is 78 dp; the widest Romanian labels, "Mângâie" and "Mâncare", need 68 dp.

**Navigation bar.** 72 dp, `card`, 2 dp line on top. 26 dp icons, labels always visible. The selected tab has a
64 x 32 dp `selected` pill with outline behind the icon, and a bold label.

**Filters and years** (Memories). Filters are raised pills, 56 dp high; the selected one has a tick. Years are flat outlined pills,
44 dp high in a 56 dp touch row, and scroll sideways. The selected year follows the scroll, as now. Both rows are hidden
when the app has no photos at all. If only the chosen cat has none, keep the filters so people can go back.

**Photo print.** White print (`#FFFDF8` day and night) with outline, 7 dp border, square photo, caption below in `#2A2438`,
centred, at most 2 lines. No caption: the same 7 dp border at the bottom. Tilt between -1.8° and 1.5°, and a strip of tape
(44 x 14 dp; yellow, red or green `#8FB58F`), both picked from the photo's index so they never change while
scrolling. Two per row, oldest year first. A year heading is Fraunces 26 sp followed by a dashed line.

**Empty Memories.** An empty print with a dashed outline and a paw, Mițura asleep on a rug, then the two existing texts.

**Settings.** Three separate raised rows, 64 dp high, with a 26 dp round marker. The chosen row is `selected`. Below: both cats on a rug,
a heart, and the dedication in a dashed box.

**Photo viewer.** Same behaviour. Background `#1B2140`, caption panel `#262D52` with light text in both modes, and a raised "Închide" button.

## Motion

| What | How |
|---|---|
| Lamp on or off | all colours and the veil cross-fade together, 900 ms (the current veil timing) |
| Need ring | fills to the new value in 600 ms, as now |
| Button press | face drops onto its edge in 80 ms, back in 120 ms |
| Hearts number | a short pop to 1.12x when it grows, 200 ms |
| Hearts and sparkles | rise 90 dp and fade, as now |
| Cats | current tail, blink, breathing and walking |

If animations are switched off on the phone, the bubble stops bobbing and buttons and colours change at once.

## Small screens and large text

Keep the current `compact` rule (less than 600 dp of height). When compact: rings 36 dp with 18 dp icons, tool buttons 64 dp high
with 28 dp icons, vertical gaps 4 to 6 dp. Check every Home change at 360 x 640 dp and at 1.5x text, in Romanian.
The empty Memories page has to scroll when it doesn't fit.

## Build order

Each step leaves the app working. Paths are under `app/src/main/java/com/kalico/app/` unless they start with `res/`.

1. **Fonts and colours.** Add `res/font/fraunces.ttf` and `res/font/atkinson_next.ttf` (with their licence texts in `assets/licenses/`).
   `minSdk` 26 supports variable fonts through `FontVariation`. In `ui/theme/Theme.kt`: the tokens above as a `KalicoColors` class with
   day and night sets in a `CompositionLocal`, also mapped onto the Material scheme, and the type table. Set `res/values/colors.xml` `cream` to `#F6F2E9`.
2. **Building blocks.** New `ui/Icons.kt` (icons from path data via `PathParser`, drawn on a Canvas) and `ui/Parts.kt` (raised
   button, outlined card, dashed line, need ring).
3. **Navigation and night mode.** `MainActivity.kt`: new bar, and `KalicoTheme(night = ...)` from `lampOn`. `HomeViewModel` belongs to the
   activity, so `viewModel()` there returns the same one. Use day colours until its state has loaded. Switch the status bar icons to light at night.
4. **Cats.** `cats/CatDrawing.kt` and `cats/CatProfile.kt`: outlines, new shapes, night colours.
5. **Room.** `home/RoomScene.kt`: new drawing and `RoomLayout` values. Split the night layers so the cats can go between them.
6. **Home.** `home/HomeScreen.kt`: needs card, badge, tool buttons, bubbles, particles, held items, and the night drawing order.
7. **Memories.** `memories/MemoriesScreen.kt`: filters, years, prints, empty page, viewer.
8. **Settings.** `settings/SettingsScreen.kt` and `settings_about` in `res/values` and `res/values-ro`.
9. **App icon.** `res/drawable/ic_launcher_foreground.xml`: both cats' outlined heads (Kali in front, Mițura behind) on `#C9DDD0`.
10. **Check.** Screenshots of all five screens next to the mockup, then 360 x 640 dp, 1.5x text, English, TalkBack labels, and no emoji left in the interface.
