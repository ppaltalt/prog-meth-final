# Untitled Fishing Game
A Simple JavaFX Fishing Game.

### Inheritance
abstract class Bait:
3 Child classes - NormalBait, RareBait, SuperBait
NormalBait: Unlimited, Can catch Common and Rare.
RareBait: Limited, Costs 100 Points. Can catch Common, Rare and Super Rare. 
SuperBait: Limited, Gained from catching "Super Bait". Can catch Rare, Super Rare and SSR. Does not catch Common.

### Interface
abstract class Fish:
30 Different Fish as separate child classes. Implementing one or multiple FishBehavior.

abstract class FishBehavior:
Children of this class are interfaces that describe the behavior of fish during minigames. Fish can have multiple behaviors.
Examples are:
- BobbingBehavior (default Fish moving up and down)
- JoltingBehavior (Fish may periodically jolt in different directions)

### Polymorphism
