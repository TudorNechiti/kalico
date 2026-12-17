# Kalico gameplay plan: three rooms, a cat's day, four different touches

A plan only. Nothing here is built yet. Pick what you want and it gets built in the order at the end.

## Summary

**The house.** Three rooms in a row: **Bucătărie** (kitchen), **Sufragerie** (living room) and **Dormitor** (today's
geranium room, unchanged). A strip of three big buttons under the needs card switches rooms. Each button shows the
little faces of the cats that are in that room, so you always see where Kali and Mițura are without looking for them.

**The cats' day.** The cats move around on their own, and where a cat is tells you what she wants: by her bowl in the
kitchen she is hungry, by the toy basket she wants to play, in her sleeping spot she is napping. Mițura naps about a
third of the day in the living room armchair. Kali naps less, and curiously follows you from room to room. Naps end by
themselves. A sleeping cat can always be petted, and she purrs without waking.

**The four actions** stop being "drag a finger over a cat":

| Action | What you do | What you touch | The feeling |
|---|---|---|---|
| **Mângâie** (pet) | rest a finger on the cat and keep it there | the cat | calm; she purrs under your finger |
| **Mâncare** (food) | tap a bowl once | her bowl in the kitchen | you call her and she comes to you |
| **Periază** (brush) | long strokes with a brush | the cat's coat | tidy; loose fur flies off until she shines |
| **Joacă** (play) | tap or drag on the floor | a ball of yarn | lively; she crouches, wiggles and pounces |

**Two things in today's app that this plan fixes.** (1) A cat that dozes off while the lamp is on never gets her energy
back until someone turns the lamp off, so she can sleep for days. (2) Petting gives a heart every 0.65 seconds for as
long as you rub, which is the one way hearts can be collected endlessly.

**Saved progress carries over.** Hearts, needs, litter box and lamp keep their saved values; nothing is renamed or deleted.

## Decisions for you

| # | Question | My recommendation |
|---|---|---|
| 1 | What does the family call today's room? It keeps the lamp and the litter box. | **Dormitor.** Tell me if another word is more natural at home ("camera mică", "odaie"). |
| 2 | Cleaning: keep the sponge, or change to a brush? | **Brush.** Cats are brushed, not washed, and brushing looks and feels different from petting. The button becomes "Periază". |
| 3 | How much should the cats sleep by day? | **Mițura about a third of the day, Kali about a fifth**, in naps of an hour and a half. Less than that and Mițura's age doesn't show; more and Mom finds her asleep too often. |
| 4 | Petting hearts: today unlimited. | **One heart per cat per cuddle, again after about an hour.** Hearts already collected stay. |
| 5 | Vibration (a purr under the finger, a rattle of kibble, a thump at the pounce)? | **Yes, soft, with an on/off switch in Setări.** It is what makes petting feel like petting. |
| 6 | Things I invented about the cats. Please correct them. | See "Questions about the real cats" below. Each one is a small change. |

## The owner's answers (17 December 2026)

- Agreed with this plan and its recommendations.
- **Sleeping spots:** Kali loves the balcony and sleeps there a lot. Mițura has no fixed place. Really, both roam and sleep
  anywhere. So naps should happen in varied spots in all rooms, not always the armchair and the rug, and Kali needs a
  balcony spot (for example a balcony door with her bench, in one of the rooms). This replaces the fixed nap spots below.
- The photos show the family's real home: a kitchen with orange tiles and beige wall tiles, a living room carpet with brown
  swirls, and Kali's bench on the balcony. Base the new rooms on those.

## The rooms

```
   BUCĂTĂRIE              SUFRAGERIE                DORMITOR
 ┌──────────────┐      ┌─────────────────┐      ┌──────────────────┐
 │ cupboard,    │      │ photo frame     │      │ lamp   window    │
 │ kibble box,  │ ◄──► │ armchair        │ ◄──► │        frame     │
 │ clock        │      │ toy basket      │      │ rug   litter box │
 │ two bowls    │      │ round rug       │      │                  │
 └──────────────┘      └─────────────────┘      └──────────────────┘
     eating          daytime, play, naps        night, lamp, litter
```

| Room | What it is for | What is in it | What can be touched |
|---|---|---|---|
| **Bucătărie** | eating | butter-yellow wall with a band of tiles, checked floor, a cupboard with the kibble box on top, a wall clock showing the real time, a mat with two bowls, each with the cat's name under it | the two bowls |
| **Sufragerie** | daytime: lounging, play, Mițura's naps | warm peach wall, plank floor, a round rug, an armchair with a cushion, a basket with the yarn in it, a large photo frame | the frame (opens the photo), the basket (same as pressing Joacă), the floor |
| **Dormitor** | night, and Kali's naps | exactly today's room | the lamp, the litter box, the frame, the floor |

Cats can be touched in every room. Each room has its own wall and floor colour so nobody has to read to know where
they are. The new rooms have no window, which keeps their night version simple.

**Moving between rooms.** One way only: the **room strip**, three raised buttons between the needs card and the room,
at least 56 dp high, with the current room in lamp yellow. The picture slides sideways in the direction of the map
(about 300 ms, or at once if the phone has animations off). There is no swiping, because a sideways finger already
means petting, brushing or playing. The strip costs the room about 60 dp of height. By my arithmetic a small phone
(360 x 640 dp) still leaves the room about 280 dp and the cats their full size, but this has to be checked on a phone.

**Where is each cat?** On each room button, a small cat face for every cat inside: Kali's with her ginger mask,
Mițura's with her tabby M. A sleeping cat's face has closed eyes and a small "z". If you choose an action and no cat
is in the room, the hint line says where they are ("Kali e în bucătărie."). The app opens in the room you left.

**When and why a cat changes rooms.** Each cat follows the first rule that applies. She is never moved while you are
touching her or in the middle of eating or playing. Walking to the next room takes a few seconds: she walks off the
side of the picture and in at the side of the next one. Kali trots and Mițura strolls.

| # | When | Where she goes |
|---|---|---|
| 1 | The lamp is off | Dormitor, asleep on the rug, as today |
| 2 | She is napping | her nap spot: Mițura the armchair in Sufragerie, Kali the rug in Dormitor |
| 3 | Her bowl is full and she has room for it | Bucătărie, and she eats |
| 4 | She is hungry (food under 45) | Bucătărie, sitting by her empty bowl, looking at it and at you |
| 5 | You are playing with the yarn | the room you are in (see Play) |
| 6 | She wants to play (play under 45) | Sufragerie, sitting by the toy basket |
| 7 | Nothing in particular | Sufragerie mostly. Kali wanders more and follows you (see below) |

Rules 4 and 6 make the wish visible from the room strip alone. The thought bubbles stay as they are.

**What happens to today's things.**
- **Lamp:** stays in Dormitor and is the bedtime switch for the whole house. When it goes off, all three rooms and the
  whole app turn night blue, and the cats walk to Dormitor and lie down. In the other rooms the hint says where the lamp is.
- **Litter box:** stays where it is, same rules and same two hearts. New: a tap shows a small scoop lifting the lumps.
- **Photo frame:** stays in Dormitor. Sufragerie gets a second, larger frame showing a different random photo.
- **Needs card:** stays at the top in every room and always shows both cats. The sponge in the third ring becomes a brush.
- **Hearts badge:** top left of every room, as now.

## The cats' day

**Night** works as today: the lamp decides. Lamp off means both sleep in Dormitor until someone turns it on. When it
comes on, each cat stretches (front paws forward, bottom up), yawns and sits up. Energy fills faster than today, so a
short night is enough.

**Naps** are new, and belong to each cat:

| | Kali | Mițura |
|---|---|---|
| Awake between naps | about 6 hours | about 3 hours |
| A nap lasts | about 1.5 hours | about 1.5 hours |
| Share of the day asleep | about a fifth | about a third |
| Nap spot | the rug in Dormitor | the armchair in Sufragerie |
| Before the nap | yawns, moon bubble, walks off | yawns, moon bubble, walks to her armchair |

A nap starts when energy reaches 30 and ends by itself when it is back at 75. Playing uses a little energy, as today,
so a good game is followed by a nap sooner. All of this is worked out from the clock, so it is also right after the
app has been closed for a day or a month.

**A sleeping cat.**
- You can **pet** her. She doesn't wake: an ear flicks, the tail tip moves, the purr is slower and softer. Same heart rule.
- You can **fill her bowl**. It waits for her, and she eats when she wakes.
- You **can't brush or play** with her. Nothing bad happens if you try: the brush or yarn simply doesn't disturb her,
  and the hint says "Sst… Mițura doarme. O poți mângâia ușor."
- She **wakes** when the nap is over, or when the lamp is turned on in the morning. Kali also wakes when kibble rattles
  into her bowl. Mițura sleeps on and eats later.

**How the two differ.**

| | Kali (younger, curious, a bit of a scaredy-cat, short and chubby) | Mițura (the older one, independent, loves play, long body) |
|---|---|---|
| Following you | trots into the room you switched to after a few seconds, most of the time | stays where she likes to be |
| Yarn | watches first, peeks in from the edge of the room, crouches and wiggles, then dashes | gets up at once and comes straight to it; she is always first |
| Food | comes running, even out of a nap | comes at her own pace |
| Brush | ears go flat for half a second at the first stroke, then she relaxes | leans into it from the first stroke |
| Petting ends with | flopping onto her side | lifting her chin and a slow blink |
| Sleep | one nap, more after play | several naps, always the armchair |

Mițura's age shows only as comfort: her own armchair, her naps, her unhurried walk, and being the keenest player in
the house. She is never slower at play, never unwell, and nothing about her gets less over time. Her numbers never change.

**Together.** Both chase the same yarn, as today. And now and then, when both are awake in one room and content, one
taps the other's tail and they chase each other across the room once. It gives no hearts; it is just nice to catch.

### Questions about the real cats

I made these up. Please correct any that are wrong.
1. Where do they really like to sleep? (I chose an armchair for Mițura and the rug for Kali.)
2. Does Kali come running at the sound of food, and does Mițura take her time?
3. How does each one take to a brush? (I made Kali wary for a moment and Mițura happy.)
4. What does each one do when petted? (Kali flops on her side, Mițura lifts her chin.)
5. Does Kali really follow people around the house? And bowl colours: I chose red for Kali, blue for Mițura.

## The four actions

The four buttons at the bottom stay, in the same order, because Mom and Grandma already know them. What a finger does
in the room depends on the chosen button. Three rules apply to all of them:

- **Nothing is timed.** Progress only ever adds up. Lifting the finger pauses and never undoes anything. A tap always
  does a smaller version of the hold or drag, so nobody has to drag.
- **The object is drawn above the finger**, not under it (today the sponge and yarn are hidden by the finger).
- **Everything happens on the floor half of the room**, within reach of a thumb. Every target is at least 56 dp.

### Mângâie: rest your finger on her

| Moment | You | The cat | You see and feel |
|---|---|---|---|
| 0 s | put a finger anywhere on a cat | looks up at the finger, ears forward | an empty heart outline appears above her head |
| 1 to 4 s | keep it there; moving or shaking is fine | leans her head into the finger, eyes close into happy curves, tail tip sways | the heart outline fills from the bottom; three small purr lines by her chest; a soft, steady purr vibration |
| about 4 s in total | nothing more | Kali flops onto her side; Mițura lifts her chin and blinks slowly | the heart pops, flies to the badge, and the badge counts up |
| after | stay as long as you like | keeps purring | purr lines and vibration go on; no more hearts for now |

- A tap counts as one second of holding, so four taps do the same.
- **Rules.** Each cat has a hidden "cuddle" value that works like the other needs. A finished cuddle gives one heart if
  the value was not already full, and fills it. It empties slowly, so a cat is ready for another heart after about an
  hour. Petting no longer raises the play ring, so play belongs to play.
- **Drawings.** Heart outline that fills, purr lines, a lying-awake pose (the sleeping body with an awake head).

### Mâncare: fill her bowl and she comes

Pressing **Mâncare** takes you to the kitchen, and both bowls bob once.

| Moment | You | The cat | You see and feel |
|---|---|---|---|
| 0 s | tap a bowl | wherever she is, her ears turn | a scoop tips over the bowl, kibble falls and piles up; three short rattles |
| 1.5 s | wait | walks in from the side (Kali trots, Mițura strolls), or starts at once if she was waiting by the bowl | her face moves to "Bucătărie" on the room strip |
| then about 5 s | watch | eats, head down, tail still | the heap shrinks in three steps; a faint tick with each bite |
| end | nothing | licks her lips, sits up and looks at you | a heart rises to the badge, the food ring fills, the bowl is empty |

- Each cat eats only from her own bowl. **Asleep:** the bowl stays full. "Bolul o așteaptă pe Mițura când se trezește."
- **Not hungry:** she sniffs it and eats later. "Kali e sătulă. Mănâncă mai târziu." **Full bowl tapped:** it wiggles. "Bolul e deja plin."
- **Rules.** As today: one heart if she was not already full, the same amount of food, the litter box fills a little.
  A bowl can only be filled when empty and a full cat gives no heart, so tapping collects nothing.
- **Drawings.** Bowls (empty, three levels of kibble), mat, scoop, kibble box, tongue for lip-licking. The eating pose exists.

### Periază: long strokes until she shines

When a cat's coat needs care (under 45), she is drawn with two or three small tufts sticking out. It looks rumpled
and sweet, not dirty.

| Moment | You | The cat | You see and feel |
|---|---|---|---|
| before | press Periază | | a brush lies at the bottom of the room |
| 0 s | put a finger on a cat | Kali's ears go flat for a moment; Mițura leans in | the brush jumps to just above your finger |
| each stroke (about a thumb's length on her coat) | stroke in any direction, any speed | eyes half close; from the third stroke she stands up and arches her back, tail high | a tuft in her own fur colour comes off and floats down; one tuft on her coat disappears; a light tick |
| coat is full | nothing | shakes herself once, sits and looks pleased | three sparkles, a heart to the badge. Hint: "Kali are blănița lucioasă." |
| after | more strokes if you like | enjoys them | no tufts, no hearts |

- A tap counts as one stroke. From a rumpled coat it takes about ten strokes, usually five or six.
- **Rules.** Exactly today's cleaning rule: each stroke adds a little, and the stroke that completes the coat gives
  the one heart. The need is renamed from "Curățenie" to "Blăniță".
- **Drawings.** Brush icon (replaces the sponge on the button, in the ring and in the thought bubble), fur tufts on
  the coat, floating tuft. The standing pose is the walking drawing with straight legs.

### Joacă: roll the yarn and watch them hunt

Works in whichever room you are in.

| Moment | You | The cat | You see and feel |
|---|---|---|---|
| 0 s | tap a spot on the floor, or drag along it | awake cats in the room turn their heads to follow | the yarn rolls to the spot (or follows just above your finger), leaving a loose thread behind it |
| 1 to 3 s | keep it moving, or tap again | Mițura comes straight over. Kali crouches, wiggles her bottom, then dashes | cats in other rooms hear it: Mițura walks in, Kali first peeks round the edge |
| when she reaches it | nothing | pounces with both front paws and holds the yarn for a second | a small thump; a heart rises if she still wanted to play; the play ring grows |
| she has had enough | nothing | lies down beside the yarn, tail swishing, and just watches it | Hint: "Mițura s-a jucat destul și se odihnește." |
| you lift the finger | | sits | the yarn rolls back to its place |

- **Rules.** As today: each catch raises play, costs a little energy, and gives a heart only while she still wants to
  play. If it makes her sleepy she yawns and walks off to nap. Both asleep: "Amândouă dorm acum.", and the yarn just rolls.
- **Drawings.** Crouch pose (also used for the morning stretch), the thread behind the yarn, toy basket. The pounce is
  tried first with the walking drawing (legs flung out, body tilted) and only drawn new if that looks wrong.

### The rules, in numbers

| Value | Today | Plan |
|---|---|---|
| Energy while awake | minus 2.5 an hour, both cats | Kali minus 8, Mițura minus 15 an hour |
| Energy while asleep | plus 12 an hour, only when the lamp is off | plus 30 an hour, in naps and at night |
| Nap | starts at 30, never ends by itself | starts at 30, ends at 75 |
| Petting | a heart every 0.65 s; plus 3 play | one heart per finished cuddle when the hidden cuddle value is under 95; it drops 5 an hour |
| Feeding, brushing, play, litter box, the floor of 20 | | unchanged; the floor applies to the cuddle value too |
| New saved values | | per cat: cuddle (starts at 85), napping (no), bowl full (no); the room you were in (Dormitor) |

Where each cat is and what she is doing is not saved. It is worked out from the saved values and the clock each time.
The existing tests for hearts stay and get new ones for naps, the cuddle heart and the waiting bowl.

## Romanian texts

| Where | Romanian | English |
|---|---|---|
| Room buttons | Bucătărie · Sufragerie · Dormitor | Kitchen · Living room · Bedroom |
| Third button (was "Curăță") | Periază | Brush |
| Third need (was "Curățenie") | Blăniță | Coat |
| Hint, Mângâie (second sentence only in Dormitor) | Ține degetul pe o pisică și o să toarcă. Atinge lampa pentru somn. | Rest a finger on a cat and she will purr. Tap the lamp for bedtime. |
| Hint, Mâncare | Atinge un bol ca să pui mâncare. | Tap a bowl to fill it. |
| Hint, Periază | Plimbă peria pe blănița pisicii. | Stroke the cat's coat with the brush. |
| Hint, Joacă | Atinge podeaua și ghemul se rostogolește acolo. | Tap the floor and the yarn rolls there. |
| Night, other rooms | Sst… e noapte. Lampa e în dormitor. | Shh… it's night. The lamp is in the bedroom. |
| No cat in this room | Aici nu e nicio pisică acum. Kali e în bucătărie. (or: în sufragerie, în dormitor) | No cat here right now. Kali is in the kitchen. (living room, bedroom) |
| Brush or yarn near a sleeping cat | Sst… Mițura doarme. O poți mângâia ușor. | Shh… Mițura is asleep. You can pet her gently. |
| Bowl filled, cat asleep | Bolul o așteaptă pe Mițura când se trezește. | The bowl will be waiting when Mițura wakes. |
| Bowl filled, cat not hungry | Kali e sătulă. Mănâncă mai târziu. | Kali is full. She'll eat later. |
| Full bowl tapped | Bolul e deja plin. | The bowl is already full. |
| Coat finished | Kali are blănița lucioasă. | Kali's coat is shining. |
| Played enough | Mițura s-a jucat destul și se odihnește. | Mițura has played enough and is resting. |
| Joacă, both asleep | Amândouă dorm acum. | They're both asleep now. |
| Room button, read aloud | Sufragerie. Aici e Mițura, doarme. / Nicio pisică aici. | Living room. Mițura is here, asleep. / No cat here. |
| Setări | Vibrații: Pornite / Oprite | Vibration: On / Off |

The app fills in the cat's name; both are "she", so one wording fits both. The night hint in Dormitor stays as today.

## What has to be drawn

All of it in the same style as `cats.html` and the geranium room, and first as a mockup to look at.

| What | For | Size of the job |
|---|---|---|
| **Crouch / stretch** pose, each cat (front low, bottom up) | play, waking | the only fully new body: 2 drawings |
| **Lying awake** pose, each cat (sleeping body, awake head) | petting, resting after play, the armchair | small: 2 head placements |
| Standing and pouncing | brushing, play | none at first: the walking drawing with its legs moved |
| Head details: yawn, tongue, Kali's flat ears | waking, eating, brush | small |
| Small cat faces, awake and asleep, each cat | room strip | small; from the head drawings |
| Fur tufts on the coat, floating tuft, heart outline that fills, purr lines | brushing, petting | small |
| Brush icon (replaces the sponge), litter scoop, thread behind the yarn | button, ring, bubble, litter box, play | small |
| **Kitchen:** wall, tiles, checked floor, cupboard, kibble box, clock, mat, bowls with four fill levels, scoop | | large |
| **Living room:** wall, floor, round rug, armchair with cushion, toy basket, large frame | | large |

Night needs no new drawings: the same dark veil goes over the new rooms and the cats already have night colours.

## Build order

Each step leaves a working app that can be sent to Mom and Grandma.

| # | Step | Size | After it |
|---|---|---|---|
| 1 | **Petting and brushing feel different.** Hold-to-pet with the filling heart, purr and the new heart rule. Brush instead of sponge, with tufts and the shake. Objects drawn above the finger. Vibration and its switch. New hints. | small | The two most alike actions are now clearly different, in today's one room, with almost nothing new to draw. |
| 2 | **Naps.** Each cat's own rhythm, naps that end by themselves, stretch and yawn, what a sleeping cat allows. | medium | The cats have a day, and the stuck-asleep fault is gone. Needs the crouch/stretch drawing. |
| 3 | **Play and food get their objects.** Yarn by tap or drag with crouch and pounce. Two bowls, for now at the front of today's room: tap to fill, the cat walks over and eats, the bowl waits for a sleeping cat. | medium | All four actions are different. |
| 4 | **Three rooms.** Room strip with cat faces, kitchen and living room, cats choosing and changing rooms, bowls move to the kitchen, second frame, night in every room. | large | The whole house. |
| 5 | **Character.** Kali follows you and peeks before playing, Mițura's armchair, the tail-tap chase, the kitchen clock, the litter scoop. | small | The two cats feel like themselves. |
| 6 | **Check.** A small phone, large text, Romanian and English, the screen reader, animations off, and an update over an old saved game. | small | Ready to send. |

## Later: the cats on the phone's home screen (not part of the build order)

| Way | Permissions | Battery | Does it get in the way? |
|---|---|---|---|
| **Live wallpaper** | none; it is chosen once in the phone's wallpaper settings | very low if it only draws while a cat is crossing | no: the cats are behind the icons and touches go straight through |
| **Widget** | none | very low | no, but it can't really animate, sits in a fixed box and takes up icon space; good only for a still picture of what the cats are doing |
| **Drawing over other apps** | a special permission granted on a warning screen in Settings, plus a permanent notification | the highest; it has to keep running | yes: it sits on top of every app, not only the home screen, and can catch taps meant for something else |

**Recommendation: a live wallpaper**, as you were leaning. It shows a photo the family picks in Kalico's Setări (the
app keeps its own copy, so no storage permission is needed), or the geranium room if they pick none. Most of the time
it is just that still picture. Every few minutes, while the home screen is showing, one cat walks or runs across the
bottom and it goes still again. At night, or while a cat naps in the app, she doesn't appear. Setting the wallpaper
takes a few taps in the phone's own settings, so it is something to do for Mom and Grandma once. On some phones the
lock screen keeps its own separate picture. This replaces the "Android overlay" idea in the README.

**What to keep in mind while building the steps above.**
- Keep the cat drawing as plain "draw this cat, in this pose, at this moment, here" with nothing in it that needs the
  app's screens, so the wallpaper can use the very same drawings.
- Keep "where is each cat and what is she doing" as one rule worked out from the saved values and the clock (step 4
  does this). The wallpaper then reads the same saved game and agrees with the app.
- Keep every pose in the same box, facing left and mirrored for the other way, as `cats.html` does now. Walking
  across a screen then needs nothing new.
- The wallpaper only looks. It never changes needs or hearts.
