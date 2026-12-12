# Fishing Game: Guide

A simple fishing game. The goal is to catch all 30 fish. Which fish you can catch depends on the time on your computer's clock and the bait on the hook.

It uses Java 25 with **JavaFX 25** for the window (Stage, Scene, Canvas, AnimationTimer) and `javax.sound` for sound. You don't install JavaFX yourself: the `org.openjfx.javafxplugin` Gradle plugin downloads it, and JUnit 5 for the tests, the first time you build. The project includes the Gradle wrapper (`gradlew`, `gradlew.bat` and the `gradle/` folder), so you don't need to install Gradle. On Windows type `gradlew` instead of `./gradlew`.

## Run it

| What | IntelliJ IDEA | Terminal |
| --- | --- | --- |
| Open the project | File > Open, pick the `fishing-game` folder (it loads as a Gradle project) | |
| Play | Gradle panel > Tasks > application > run (or run `fishing.ui.Main`) | `./gradlew run` |
| Run the tests | Right-click `src/test/java` > Run 'All Tests' | `./gradlew test` |
| Build the jar | Gradle panel > Tasks > build > build | `./gradlew build` |
| Start the jar | Double-click `build/libs/fishing-game-1.0.jar` | `java -jar build/libs/fishing-game-1.0.jar` |
| Make the Javadoc | Gradle panel > Tasks > documentation > javadoc | `./gradlew javadoc` (output: `build/docs/javadoc`) |

**The jar** has JavaFX for Windows, Linux and Apple Silicon Macs packed inside it (about 12 MB), so it runs from any folder with just Java 25 installed. When it starts, JavaFX prints `WARNING: Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`. That only means JavaFX is inside the jar instead of on the module path; the game works normally. `Main` doesn't extend `Application` on purpose: `java -jar` refuses to start a jar whose main class is an `Application` when JavaFX is inside the jar, so `Main` calls `Application.launch(FishingApp.class)` instead.

## How to play

1. **Cast:** hold the left mouse button on the lake. A power meter goes up and down. Let go to cast.
2. **Cast bonus:** the gold part of the meter is the cast bonus window. Let go inside it and the next fish you catch counts twice (x2 points, or 2 baits for a bait fish). The window is used up by one cast, hit or miss, and only comes back after you catch a fish.
3. **Wait:** after 3 to 10 seconds a fish takes the bait and a "!" appears over the bobber. Clicking before that reels the empty line back in.
4. **Hook it:** click within half a second of the "!" or the fish swims away.
5. **Minigame:** a black bar appears on the right. Hold left click to raise the Catch Zone, let go to drop it. Keep the fish inside the Catch Zone to fill the progress bar. A full bar catches the fish. You have 20 seconds (the hourglass), then the fish swims away.
6. **Shock:** press SPACE to shock the fish. If the fish is in the Catch Zone the progress bar jumps up by 20%. Either way the shock then needs 3 seconds to recharge.
7. Click to close the catch card or to try again after losing a fish.

On the lake, click a bait slot (top left) to put it on the hook, + to open the shop, the book (bottom left) to see your collection, and the house or ESC for the menu. ESC also goes back from the shop and the collection, and ENTER on the menu starts fishing. The bait slots and the book are locked while a cast is under way.

## The rules

**Time periods** (from the computer's clock). Each fish only bites in its own period.

| Period | Clock time |
| --- | --- |
| Day | 6:00-11:59 |
| Afternoon | 12:00-17:59 |
| Night | 18:00-5:59 |

**Baits** and the chance of each rarity biting:

| Bait | How you get it | C | R | SR | SSR |
| --- | --- | --- | --- | --- | --- |
| Normal Bait | unlimited | 0.66 | 0.33 | 0.01 | 0 |
| Blue Bait | shop, 100 points | 0 | 1 | 0 | 0 |
| Wormfish | catch a Wormfish | 0 | 0.8 | 0.2 | 0 |
| Mega Bait | shop, 1000 points | 0 | 0 | 1 | 0 |
| Gold Wormfish | catch a Gold Wormfish | 0 | 0.6 | 0.3 | 0.1 |

If a rarity has no fish in the current period (for example SSR fish only bite at Night), it is skipped and the other chances are scaled up so they still add up to 1. The bait is used up when a fish takes it.

**Points:** base points are 10 (C), 50 (R), 100 (SR) and 1000 (SSR). The Goldfish is a Rare fish worth 300. The points you get are `floor(basePoints * (1 + discoveredFish * 0.08))`, where `discoveredFish` is how many different fish you had caught before this one. The Wormfish and Gold Wormfish give their bait instead of points.

**Behaviours** in the minigame: Bobbing (up and down), Sinking (sinks to the bottom, then jumps up to a random height), Jolting (sudden jumps), Hiding (fades out for a while) and Tricking (makes see-through clones). Each fish gets a behaviour set from its rarity and period:

| Rarity \ Period | Day | Afternoon | Night |
| --- | --- | --- | --- |
| C | GENTLE | QUICK | SINKING |
| R | BOB_AND_HIDE | BOB_AND_JOLT | BOB_AND_JOLT |
| SR | RESTLESS | RESTLESS | TRICKY |
| SSR | - | - | SSR_MOVES |

GENTLE and QUICK are bobbing (QUICK is faster), SINKING is sinking, BOB_AND_HIDE is bobbing + hiding, BOB_AND_JOLT is bobbing + jolting, RESTLESS is bobbing + jolting + sinking, TRICKY is bobbing + jolting + 2 clones, and SSR_MOVES is bobbing + jolting + hiding + 5 clones. In the minigame every fish is drawn with its rarity's picture, so you only see which fish it is once you catch it.

## How the code is laid out

```
src/main/java/fishing/
  model/            the game's data (no JavaFX code)
    Rarity, TimeOfDay, Player, Inventory, FishCollection, Purchasable, NotEnoughPointsException
    fish/           abstract Fish + one class for each of the 30 fish
    bait/           abstract Bait + NormalBait, BlueBait, WormBait, MegaBait, GoldWormBait
    behavior/       FishBehavior and FishAppearance interfaces, GhostClone,
                    Bobbing, Sinking, Jolting, Hiding and Tricking behaviours, BehaviorSet
  logic/            the rules (no JavaFX code)
    FishingSession        one cast from start to end
    LineBalanceMinigame   the minigame
    CatchPicker           picks which fish bites (rarity from the bait table, then a fish from this period)
    CastMeter, Shop, FishCatalog, GameState, GameClock, FishingPhase
  ui/               JavaFX: Main, FishingApp, GameWindow, GameScreen + Menu/Fishing/Shop/Collection
                    screens, Palette. The lake screen is one Canvas drawn by ScreenPart subclasses:
                    LakeScene, CastPowerBar, BaitPanel, Hud, FishingBar, CatchCard
  util/             SoundManager, ImageLoader
src/main/resources/
  sounds/           .wav sound effects
  images/           pictures (see images/README.txt)
src/test/java/      JUnit tests for the model and logic classes
```

**Inheritance:** `Fish` -> 30 fish classes, `Bait` -> 5 baits, `ScreenPart` -> the lake screen parts, `GameScreen` -> the screens. **Interfaces:** `FishBehavior` (every behaviour), `FishAppearance` (Hiding and Tricking, which change how the fish looks), `Purchasable` (the shop items). **Polymorphism:** the minigame adds up `move()` from a list of `FishBehavior` without knowing which kinds they are; `Fish.onCaught()` gives points, but `Wormfish` and `GoldWormfish` override it to give bait; `Goldfish` overrides `getBasePoints()`; the shop sells any `Purchasable`.

## Add a fish

1. Copy `Trout.java` in `model/fish`, rename it, and change the constructor. Use the behaviour set from the table for its rarity and period.
2. Add `allFish.add(new YourFish());` in the `FishCatalog()` constructor.
3. Put its picture in `src/main/resources/images/Fish/`.

The tests `everyFishHasBehaviorsAndAPicture` and `everyFishUsesTheBehaviorSetFromTheTable` check every fish in the catalog.
