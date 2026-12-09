# Fishing Game Framework: Guide

This is the fishing game described in `README.md`. It runs as-is with 30 collectible fish,
five baits and the full cast-bonus and line-balance minigame rules. The pictures for the
example fish and the extra fish are already in `src/main/resources/images`.

It uses only plain Java 21 (Swing for the window, `javax.sound` for sound), so there is nothing
extra to install. JUnit 5 is used for the tests and Gradle downloads it for you. The project
includes the Gradle wrapper (`gradlew`, `gradlew.bat` and the `gradle/` folder), so you don't
need to install Gradle: the first run downloads it. On Windows type `gradlew` instead of
`./gradlew`.

## Run it

| What | IntelliJ IDEA | Terminal |
| --- | --- | --- |
| Open the project | File > Open, pick the `fishing-game` folder (it loads as a Gradle project) | |
| Play | Run `fishing.ui.Main`, or Gradle panel > Tasks > application > run | `./gradlew run` |
| Run the tests | Right-click `src/test/java` > Run 'All Tests' | `./gradlew test` |
| Build the jar | Gradle panel > Tasks > build > build | `./gradlew build` |
| Start the jar | Double-click `build/libs/fishing-game-1.0.jar` | `java -jar build/libs/fishing-game-1.0.jar` |
| Make the Javadoc | Gradle panel > Tasks > documentation > javadoc | `./gradlew javadoc` (output: `build/docs/javadoc`) |

Eclipse works too: File > Import > Gradle > Existing Gradle Project.

**Controls:** hold the left mouse button to charge a cast and release it to cast. Click the left
mouse button when a fish bites to hook it. During the fight, hold the left mouse button to raise
the catch zone and release it to let the zone sink. SPACE shocks the fish; a shock outside the
catch zone is wasted but still starts the 3 second cooldown. Mouse clicks also choose bait, open
the shop and the collection. The fight timer only appears once the minigame starts.

**Cast bonus:** a wide gold band sits near the top of the power meter. Release inside it and the
next fish you land is doubled: twice the points, or twice the bait from a special catch. The
window is used up by one cast attempt. It only comes back after you land a fish, so missing it
and re-casting does not let you retry immediately.

**During the fight:** the fish is shown as a generic picture for its rarity, so the species is a
surprise until it is landed. The progress bar can fall to zero without losing the fish; only
running out of time lets it get away.

**Time:** the menu's *Time* drop-down switches from the real clock to a fixed Day, Afternoon or
Night, so you can show night fish at any hour. The computer clock is mapped as Day 06:00-11:59,
Afternoon 12:00-17:59 and Night 18:00-05:59.

**Goal:** catch all 30 fish in the log book. The Wormfish and Gold Wormfish also give bait when
you land them.

## How the code is laid out

```
src/main/java/fishing/
  model/            the game's data, no window code
    Rarity, TimeOfDay, Player, Inventory, FishCollection,
    Purchasable, CatchReward, NotEnoughPointsException
    fish/           abstract Fish + the 30 species + Wormfish/GoldWormfish special catches
    bait/           abstract Bait + NormalBait, BlueBait, WormBait, MegaBait, GoldWormBait
    behavior/       FishBehavior + Bobbing, Jolting, Darting, Sinking, Tricking, Hiding
  logic/            the rules, no window code
    FishingSession        one cast from start to finish (the main state machine)
    LineBalanceMinigame   the fight, catch zone, shock and timeout
    CatchPicker           which fish bites (bait rarity table, then the clock)
    CastMeter, Shop, FishCatalog, GameState, GameClock (+ SystemGameClock, FixedGameClock),
    FishingPhase, MinigameResult, FishingEventListener
  ui/               Swing screens: GameWindow, GameScreen + Menu/Fishing/Shop/Collection screens
  util/             SoundManager, ImageLoader
src/main/resources/
  sounds/           placeholder .wav effects (replace them with better ones any time)
  images/           fish and UI pictures (see images/README.txt)
src/test/java/      JUnit tests for every model and logic class
```

`model` and `logic` never touch the window, so everything in them can be unit tested. The screens
only send mouse clicks and SPACE presses to `FishingSession` and draw what it reports.

## The rules in one place

### Rarities and points

| Rarity | Base points | Notes |
| --- | --- | --- |
| Common | 10 | Easiest to hook and land |
| Rare | 50 | Faster, shorter hook window |
| SR | 100 | Faster again |
| SSR | 1000 | Hardest and worth the most |

Of the 30 collectible fish, 15 are Common, 7 are Rare, 6 are SR and 2 are SSR.

The points a catch awards are
`floor(basePoints * (1 + discoveredFish * 0.08))`, where `discoveredFish` is the number of
unique species already in the collection. A cast bonus doubles the result. A fish can override
its base points; `Goldfish` is a Rare fish with a x2 point value, so it is worth 100.

### Bait

| Bait | How to get it | Common | Rare | SR | SSR |
| --- | --- | --- | --- | --- | --- |
| Normal Bait | Always available | 0.66 | 0.33 | 0.01 | 0 |
| Blue Bait | Free for now | 0 | 1.00 | 0 | 0 |
| Wormfish | Catch a Wormfish | 0 | 0.80 | 0.20 | 0 |
| Mega Bait | 500 points in the shop | 0 | 0 | 1.00 | 0 |
| Gold Wormfish | Catch a Gold Wormfish | 0 | 0.60 | 0.30 | 0.10 |

If a rarity has no fish active at the current time, it is skipped and the remaining chances are
scaled back up so they still add to 1.

## Add a fish

1. Make a class that extends `Fish` (copy `Carp.java`), or add a `ConfigFish` entry to
   `FishCatalog.createDefault()` for a simple species:

```java
new ConfigFish("Burbot", Rarity.RARE, "23.png",
        random -> List.of(new BobbingBehavior(0.20, 2.5),
                new JoltingBehavior(0.20, 1.5, 3.0, random)),
        TimeOfDay.NIGHT)
```

   Leave out the times to make a fish active all day. Override `getBasePoints()` for a fish
   worth more or less than its rarity's normal value.

2. Add the fish to the list in `FishCatalog.createDefault()`. The collection, shop, picker and
   UI all read from that list automatically.
3. Put its picture in `src/main/resources/images/Fish`, or let `FishArt` draw a placeholder
   shape in the rarity's colour.
4. The test `everyFishInTheGameHasBehavioursAndAPicture` checks every fish you add.

## Add a behaviour

Make a class that implements `FishBehavior`. Its `move` method gets the frame time and the
fish's position (0 = bottom, 1 = top) and returns how far to move the fish. Behaviours are added
together, so each one only needs to do one thing. If the behaviour also changes how the fish
looks, implement `FishAppearance` as `TrickingBehavior` and `HidingBehavior` do; the minigame
then reports the fish's opacity and any clone offsets to the screen. Add a test for it in
`BehaviorTest`.

## Add a shop item or a bait

Make a class that implements `Purchasable` (name, price, and what happens when it is bought),
then add it to `Shop.createDefault()`. A bait that is sold also extends `Bait`, passing its
rarity table to the constructor. The shop screen lists stock automatically.

## Tune the difficulty

| What | Where |
| --- | --- |
| Base points, hook window, bar size, fish speed, meter fill rate | `Rarity` |
| Bar lift, gravity, bounce, meter start and drain, fight time, shock boost and cooldown | `LineBalanceMinigame` |
| Wait time, number of fake nibbles | `FishingSession` |
| Power meter speed and cast-bonus window | `CastMeter` |
| Bait prices | `BlueBait.PRICE`, `MegaBait.PRICE` |

## Where the OOP topics are (for the report)

**Inheritance**
- `Fish` is abstract and every species extends it (directly or through `ConfigFish`), so name,
  rarity, times and the default catch code are written once.
- `Bait` is abstract and each bait extends it, so the rarity table and equality are shared.
- `GameScreen` extends `JPanel` and every screen extends `GameScreen`.
- `NotEnoughPointsException` extends `Exception`, so a failed purchase is a checked error.

**Interface**
- `FishBehavior`: each movement pattern is a separate class, and a fish can have any mix.
- `FishAppearance`: an optional interface a behaviour implements to add clones or flashing.
- `Purchasable`: the shop sells anything that implements it, so new items don't change the shop.
- `GameClock`: the game can read the real clock or a fixed one without knowing which.
- `FishingEventListener`: the logic tells the screen what happened, without depending on it.

**Polymorphism**
- `LineBalanceMinigame.moveFish` calls `move()` on each behaviour without knowing its class.
- `FishingSession` calls `fish.onCaught()`: a normal fish gives points, `Wormfish` overrides it
  to give bait instead.
- `CatchPicker` asks each bait for its rarity table, so a new bait needs no picker changes.
- `Player.consumeEquippedBait` calls `isUnlimited()`, which each bait answers differently.
- `GameWindow.showScreen` calls `onEnter()` / `refresh()` on whichever screen it is.

**Access modifiers**
- Fields are `private` with getters, so nothing outside a class can put it in a bad state.
- `Fish` and `Bait` constructors are `protected`: only subclasses can call them.
- `GameScreen.window` and its helpers are `protected`: screens need them, other classes don't.
- Tuning numbers are `public static final` constants, so tests can read them.

## Still to do

- [ ] Optional: better sounds, background music, saving progress to a file.
- [ ] Optional: more unique pictures for the numbered fish.
- [ ] Report: user manual, UML (the packages above map straight to a class diagram), Javadoc.
