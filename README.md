
### Where to find everything
- .jar: https://github.com/ppaltalt/prog-meth-final/releases/tag/1.0
- report: /report/report.pdf
- javadoc: /docs/ *or* https://ppaltalt.github.io/prog-meth-final
- UML: /src/main/resources/... UML1.png, UML2.png

# Untitled Fishing Game
A Simple Fishing Game. Click to start fishing. Click again to reel in. When a fish takes the bait. The player has a small window to click to reel the fish in. 
If the player does, it starts a minigame which will determine if a fish will be caught. If the player does not click in time, the fish swims away. The goal is to catch all 30 fish. 
Fish are separated into 4 rarities. And the criteria to catch them are dependent on Time and Bait used.

### Time
There are 3 time periods, Day, Afternoon and Night. The time period is dependent on the computer's clock. Each fish can only be caught in their specific time period.

| Period | Clock Time |
|------------|-------------|
| Day        | 6:00-11:59  |
| Afternoon  | 12:00-17:59 |
| Night      | 18:00-5:59  |

### Bait
There are 5 types of Baits. 
NormalBait: Unlimited Use. Catches C and R. Very small chance to catch SR 
BlueBait: Costs 100 Points. Guaranteed to catch R.
Wormfish: Only gained by catching "Wormfish." Catches R and SR.
MegaBait: Costs 1000 Points. Guaranteed to catch SR.
GoldWormfish: Only gained by catching "Gold Wormfish." Catches R, SR and SSR.
Here is the table of rarities for each bait.

| Bait\Rarity  | C    | R    | SR   | SSR |
|--------------|------|------|------|-----|
| NormalBait   | 0.66 | 0.33 | 0.01 | 0   |
| BlueBait     | 0    | 1    | 0    | 0   |
| WormFish     | 0    | 0.8  | 0.2  | 0   |
| MegaBait     | 0    | 0    | 1    | 0   |
| GoldWormFish | 0    | 0.6  | 0.3  | 0.1 |

### Points
Points are mainly used to buy baits. They are gained from catching fish.
This is the table for base points of each rarity.

| Rarity | Base Points |
|--------|--------|
| C      | 10     |
| R      | 50     |
| SR     | 100    |
| SSR    | 1000   |

Some fish will award base points differently from their assigned base points rarity. The Goldfish for example is a Rare fish that awards 300 points instead of the usual 50.
The points award are also affected by the amount of unique fish discovered. The formula is:
`Points = floor(basePoints * (1 + (float)discoveredFish * 0.08))`

### Cast Bonus
When casting the fishing line, There is a meter and a small window for a cast bonus. If timed correctly, The next fish is caught twice, awarding x2 points and if the fish caught is a Bait, it awards 2 baits instead of one.
This bonus is only given once and is refreshed when a fish is caught. Meaning the cast bonus window will not appear a second time if the player fails the cast bonus, reels the fishing line back and tries to cast again.
The cast bonus window will only reappear after the player successfully catches another fish.

### Fishing Minigame
When a fish takes the bait and the player reels the fish in. A minigame with a vertical bar on the right starts where the player must keep the fish in the "Catch Zone" to fill up the progress bar. Once the bar is filled, 
the fish is caught. If the time runs out, then the fish swims away. The fish will try to evade by moving up and down. The player can Hold Left Click to move the Catch Zone up, and release to move the Catch Zone down. 
The player can also press SPACE to shock the fish. Shock will increase the progress bar up significantly, but only if the fish is in the Catch Zone. Shock has a cooldown of 3 seconds. 

### Fish Behavior
During the minigame, different fish behave differently. Here are all implemented behaviors
- BobbingBehavior (Fish moves up and down)
- SinkingBehavior (Fish sinks to the bottom before jumping up to a random height)
- JoltingBehavior (Fish periodically jolt in different directions)
- HidingBehavior (Fish hides periodically)
- TrickingBehavior (Fish creates clones of itself. Clones have lower opacity)

This is a table of the behavior of each Period and Rarity.
| Rarity\Period   | Day          | Afternoon    | Night        |
|-----------------|--------------|--------------|--------------|
| C               | GENTLE       | QUICK        | SINKING      |
| R               | BOB_AND_HIDE | BOB_AND_JOLT | BOB_AND_JOLT |
| SR              | RESTLESS     | RESTLESS     | TRICKY       |
| SSR             | -            | -            | SSR_MOVES    |
