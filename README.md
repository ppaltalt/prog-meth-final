# Untitled Fishing Game
A Simple JavaFX Fishing Game.

### Inheritance
abstract class Bait:
5 Child Classes
NormalBait: Unlimited Use. Catches C and R.
BlueBait: Costs 100 Points. Guaranteed to catch a R.
Wormfish: Only gained by catching "Wormfish." Catches R and SR.
MegaBait: Costs 1000 Points. Guaranteed to catch an SR.
GoldWormfish: Only gained by catching "Gold Wormfish." Catches R, SR and SSR

abstract class Fish:
4 Child abstract classes:
- CommonFish
- RareFish
- SRFish
- SSRFish

Each abstract class contains child classes for each fish.

### Interface
abstract class FishBehavior:
Children of this class are interfaces that describe the behavior of fish during minigames. Fish can have multiple behaviors.
Examples are:
- BobbingBehavior (default Fish moving up and down)
- JoltingBehavior (Fish may periodically jolt in different directions)

### Polymorphism
Different fish show different descriptions after being caught.
