# Untitled Fishing Game
A Simple Fishing Game. Hold the left mouse button to charge a cast and release it to cast the line. When a fish takes the bait, click again to reel it in. The player has a small window to click and hook the fish. 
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
BlueBait: Free for now. Guaranteed to catch R.
Wormfish: Only gained by catching "Wormfish." Catches R and SR.
MegaBait: Costs 500 Points. Guaranteed to catch SR.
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

Some fish will award base points differently from their assigned base points rarity. The Goldfish for example is a Rare fish with a x2 point value, so it awards 100 points instead of the usual 50.
The points award are also affected by the amount of unique fish discovered. The formula is:
`Points = floor(basePoints * (1 + (float)discoveredFish * 0.08))`

### Cast Bonus
When casting the fishing line, There is a meter and a gold window for a cast bonus. If timed correctly, The next fish is caught twice, awarding x2 points and if the fish caught is a Bait, it awards 2 baits instead of one.
This bonus is only given once and is refreshed when a fish is caught. Meaning the cast bonus window will not appear a second time if the player fails the cast bonus, reels the fishing line back and tries to cast again.
The cast bonus window will only reappear after the player successfully catches another fish.

### Fishing Minigame
When a fish takes the bait and the player reels the fish in. A minigame with a vertical bar on the right starts where the player must keep the fish in the "Catch Zone" to fill up the progress bar. Once the bar is filled, 
the fish is caught. The fish only swims away when the fight timer runs out; an empty progress bar does not lose it. The fish will try to evade by moving up and down. The player can Hold Left Click to move the Catch Zone up, and release to move the Catch Zone down. 
The player can also press SPACE to shock the fish. Shock will increase the progress bar up significantly if the fish is in the Catch Zone. A shock outside the Catch Zone is wasted but still starts the cooldown. Shock has a cooldown of 3 seconds. During the minigame the fish is shown as a generic picture for its rarity, so the player does not know the species until it is caught.

### Fish Behavior
During the minigame, different fish behave differently. Fish may implement one or multiple
Examples are:
- BobbingBehavior (default Fish moving up and down)
- JoltingBehavior (Fish may periodically jolt in different directions)
- TrickingBehavior (Fish creates clones of itself. Clones have lower opacity)
- HidingBehavior (Fish fades out until it is completely invisible, then fades back in)
