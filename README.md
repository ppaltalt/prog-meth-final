# Untitled Fishing Game
A Simple JavaFX Fishing Game.

### Inheritance
abstract class Bait:
3 Child classes - NormalBait, RareBait, SuperBait
NormalBait: Unlimited, Can catch Common and Rare.
RareBait: Limited, Costs 100 Points. Can catch Common, Rare and SR. 
SuperBait: Limited, Gained from catching "Super Bait". Can catch Rare, SR and SSR. Does not catch Common.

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
