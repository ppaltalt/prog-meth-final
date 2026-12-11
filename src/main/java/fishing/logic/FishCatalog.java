package fishing.logic;

import fishing.model.fish.Anglerfish;
import fishing.model.fish.Bladderfish;
import fishing.model.fish.Blobfish;
import fishing.model.fish.BlueRay;
import fishing.model.fish.BlueTang;
import fishing.model.fish.Carp;
import fishing.model.fish.Catfish;
import fishing.model.fish.Chippy;
import fishing.model.fish.Classified;
import fishing.model.fish.Clownfish;
import fishing.model.fish.Cod;
import fishing.model.fish.Eel;
import fishing.model.fish.Fish;
import fishing.model.fish.GoldWormfish;
import fishing.model.fish.Goldfish;
import fishing.model.fish.Guppy;
import fishing.model.fish.Kingfisher;
import fishing.model.fish.KoiFish;
import fishing.model.fish.Nullptr;
import fishing.model.fish.PhishingLink;
import fishing.model.fish.Pufferfish;
import fishing.model.fish.Salmon;
import fishing.model.fish.Starfish;
import fishing.model.fish.Stargazer;
import fishing.model.fish.Steamhappy;
import fishing.model.fish.Stingray;
import fishing.model.fish.Trout;
import fishing.model.fish.Tuna;
import fishing.model.fish.TungTung;
import fishing.model.fish.Wireshark;
import fishing.model.fish.Wormfish;

import java.util.ArrayList;

/**
 * The list of every fish in the game (all 30). When you make a new fish class, add it here.
 */
public class FishCatalog {
    private ArrayList<Fish> allFish = new ArrayList<>();

    /**
     * Creates the catalog with all the fish in the game.
     */
    public FishCatalog() {
        allFish.add(new Trout());
        allFish.add(new Clownfish());
        allFish.add(new Tuna());
        allFish.add(new Guppy());
        allFish.add(new KoiFish());
        allFish.add(new Catfish());
        allFish.add(new Salmon());
        allFish.add(new Cod());
        allFish.add(new Blobfish());
        allFish.add(new Carp());
        allFish.add(new Starfish());
        allFish.add(new BlueTang());
        allFish.add(new Stingray());
        allFish.add(new Pufferfish());
        allFish.add(new Eel());
        allFish.add(new Wormfish());
        allFish.add(new Goldfish());
        allFish.add(new Anglerfish());
        allFish.add(new Stargazer());
        allFish.add(new Chippy());
        allFish.add(new Kingfisher());
        allFish.add(new Bladderfish());
        allFish.add(new GoldWormfish());
        allFish.add(new Classified());
        allFish.add(new Nullptr());
        allFish.add(new BlueRay());
        allFish.add(new Wireshark());
        allFish.add(new PhishingLink());
        allFish.add(new Steamhappy());
        allFish.add(new TungTung());
    }

    /**
     * Creates a catalog with only the given fish. Used in the tests.
     *
     * @param fish the fish to put in the catalog
     */
    public FishCatalog(ArrayList<Fish> fish) {
        if (fish.isEmpty()) {
            throw new IllegalArgumentException("The catalog needs at least one fish");
        }
        allFish.addAll(fish);
    }

    /**
     * Gets every fish in the game.
     *
     * @return all fish
     */
    public ArrayList<Fish> getAllFish() {
        return allFish;
    }

    /**
     * Gets how many fish there are to collect.
     *
     * @return the number of fish
     */
    public int getFishCount() {
        return allFish.size();
    }
}
