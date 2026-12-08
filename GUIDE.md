# Fishing Game Framework: Guide

This is a working starting point for the fishing game. It runs as-is with 9 example fish. Your job is to add the rest of the fish, the pictures, and anything else you want. All the fishing rules follow the *Fishing Mechanic Design* doc.

It uses only plain Java 21 (Swing for the window, `javax.sound` for sound), so there is nothing extra to install. JUnit 5 is used for the tests and Gradle downloads it for you. The project includes the Gradle wrapper (`gradlew`, `gradlew.bat` and the `gradle/` folder), so you don't need to install Gradle: the first run downloads it. On Windows type `gradlew` instead of `./gradlew`.

## Run it

| What | IntelliJ IDEA | Terminal |
| --- | --- | --- |
| Open the project | File > Open, pick the `fishing-game` folder (it loads as a Gradle project) | |
| Play | Run `fishing.ui.Main`, or Gradle panel > Tasks > application > run | `./gradlew run` |
| Run the tests | Right-click `src/test/java` > Run 'All Tests' | `./gradlew test` |
| Build the jar | Gradle panel > Tasks > build > build | `./gradlew build` |
| Start the jar | Double-click `build/libs/fishing-game-1.0.jar` | `java -jar build/libs/fishing-game-1.0.jar` |
| Make the Javadoc | Gradle panel > Tasks > documentation > javadoc | `./gradlew javadoc` (output: `build/docs/javadoc`) |

Eclipse works too: File > Import > Gradle > Existing Gradle Project. The build settings are in `build.gradle`.

**Controls:** SPACE does everything. Hold and release to cast, press when the bobber dips, hold to raise the green zone during the fight, press to continue. On the lake, click a bait slot (top left) to put it on the hook, + to open the shop, the book (bottom left) to see your collection, and the house or ESC for the menu. Bait slots and the book are locked while a cast is under way. The hourglass shows how long the line has been in the water.

**Demo mode:** the menu's *Time* drop-down switches from the real clock to a fixed Dawn, Day, Dusk or Night, so you can show night fish in the video at any hour.

## How the code is laid out

```
src/main/java/fishing/
  model/            the game's data, no window code
    Rarity, TimeOfDay, CastZone, Player, Inventory, FishCollection,
    Purchasable, CatchReward, NotEnoughPointsException
    fish/           abstract Fish + one class per species (Carp, Trout, ... SuperBaitCatch)
    bait/           abstract Bait + NormalBait, RareBait, SuperBait
    behavior/       FishBehavior interface + Bobbing, Jolting, Darting, Sinking
  logic/            the rules, no window code
    FishingSession        one cast from start to finish (the main state machine)
    LineBalanceMinigame   the fight
    CatchPicker           which fish bites (rarity from bait + cast zone, then fish from the clock)
    CastMeter, Shop, FishCatalog, GameState, GameClock (+ SystemGameClock, FixedGameClock),
    FishingPhase, MinigameResult, FishingEventListener
  ui/               Swing screens: GameWindow, GameScreen + Menu/Fishing/Shop/Collection screens
  util/             SoundManager, ImageLoader
src/main/resources/
  sounds/           placeholder .wav effects (replace them with better ones any time)
  images/           put pictures here (see images/README.txt)
src/test/java/      JUnit tests for every model and logic class
```

`model` and `logic` never touch the window, so everything in them can be unit tested. The screens only send SPACE presses to `FishingSession` and draw what it reports.

## Add a fish

1. Copy `Carp.java` in `model/fish`, rename the class, and change the constructor and behaviours:

```java
public class Sunfish extends Fish {

    public Sunfish() {
        super("Sunfish", Rarity.RARE, "sunfish.png", TimeOfDay.DAWN, TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.20, 2.5), new JoltingBehavior(0.20, 1.5, 3.0, random));
    }
}
```

   Leave out the times to make a fish active all day.

2. Add `new Sunfish()` to the list in `FishCatalog.createDefault()`.
3. Optional: put `sunfish.png` in `src/main/resources/images/fish/`, or add a `fish("sunfish.png", ...)` line to `tools/gen_icons.py` and run `python3 tools/gen_icons.py src/main/resources/images`. Without a picture the game draws a shape in the rarity's colour.

The test `everyFishInTheGameHasBehavioursAndAPicture` checks every fish you add. Aim for 12 Common, 9 Rare, 6 Super Rare and 3 SSR, spread so every time of day has fish of each rarity.

## Add a behaviour

Make a class that implements `FishBehavior`. Its one method gets the frame time and the fish's position (0 = bottom, 1 = top) and returns how far to move the fish. Behaviours are added together, so each one only needs to do one thing. Add a test for it in `BehaviorTest`.

## Add a shop item

Make a class that implements `Purchasable` (name, price, and what happens when it is bought), then add it to `Shop.createDefault()`. The shop screen lists it automatically. `RareBait` is the example.

## Tune the difficulty

| What | Where |
| --- | --- |
| Bite chances, hook window, bar size, fish speed, meter fill rate, points | `Rarity` |
| Bar lift, gravity, bounce, meter start and drain | constants at the top of `LineBalanceMinigame` |
| Wait time, number of fake nibbles | constants at the top of `FishingSession` |
| Power meter speed | `CastMeter.SWEEP_SECONDS` |
| Deep and shallow water effects | `CastZone` |
| RareBait price | `RareBait.PRICE` |

## Where the OOP topics are (for the report)

**Inheritance**
- `Fish` is abstract and every species extends it, so name, rarity, times and the default catch code are written once.
- `Bait` is abstract and `NormalBait`, `RareBait`, `SuperBait` extend it, so the rarity check is shared and each bait only states what is different.
- `GameScreen` extends `JPanel` and every screen extends `GameScreen`, so they all get the same enter/exit hooks and helpers.
- `NotEnoughPointsException` extends `Exception`, so a failed purchase is a checked error the shop screen must handle.

**Interface**
- `FishBehavior`: each movement pattern is a separate class, and a fish can have any mix of them.
- `Purchasable`: the shop sells anything that implements it, so new items don't change the shop.
- `GameClock`: the game can read the real clock or a fixed one (tests, demo mode) without knowing which.
- `FishingEventListener`: the logic tells the screen what happened (for sounds) without depending on the screen.

**Polymorphism**
- `LineBalanceMinigame.moveFish` calls `move()` on each behaviour without knowing its class.
- `FishingSession` calls `fish.onCaught()`: a normal fish gives points, `SuperBaitCatch` overrides it to give a SuperBait instead.
- `CatchPicker` calls `bait.canAttract(fish)`: `SuperBait` overrides it to refuse the Super Bait catch.
- `Player.consumeEquippedBait` calls `isUnlimited()`, which each bait answers differently.
- `GameWindow.showScreen` calls `onEnter()` / `refresh()` on whichever screen it is.

**Access modifiers**
- Fields are `private` with getters, so nothing outside a class can put it in a bad state. For example, points only change through `earn()` and `spend()`, which refuse negative amounts.
- `Fish` and `Bait` constructors are `protected`: only subclasses can call them, because a "plain Fish" makes no sense.
- `GameScreen.window` and its helpers are `protected`: screens need them, other classes don't.
- Tuning numbers are `public static final` constants, so they can't be changed by accident and tests can read them.

## Changes from the README

- `FishBehavior` is an **interface**, not an abstract class with interface children: Java doesn't let an interface extend a class. Each behaviour is a class, and a fish returns a list of them from `createBehaviors`.
- The "Super Bait" is a catch (`SuperBaitCatch`) that bites RareBait like a Super Rare fish. Landing it adds one SuperBait to the inventory. Change this if you meant something else.

## Still to do

- [ ] Add the other 21 fish and their pictures.
- [x] Pictures for the player, the 9 example fish and the lake screen icons (made by `tools/gen_icons.py`).
- [ ] Better sounds, or keep the placeholders.
- [ ] Optional: background music, saving progress to a file.
- [ ] Report: user manual, UML (the packages above map straight to a class diagram), Javadoc (`./gradlew javadoc`).
