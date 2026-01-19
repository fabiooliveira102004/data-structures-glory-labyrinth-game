package service.riddle;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import helpers.unorderedList.HelperArrayUnorderedList;
import models.Riddles;

import java.util.Iterator;

/**
 * Manages a deck of riddles, allowing random draws without repetition.
 */
public class RiddleDeck implements RiddleDeckADT{

    private final UnorderedListADT<Riddles> allRiddles;
    private HelperArrayUnorderedList<Riddles> availableRiddles;
    private UnorderedListADT<Riddles> usedRiddles;

    /**
     * Creates a riddle deck using a list of all available riddles.
     *
     * @param allRiddles list with all riddles in the game
     */
    public RiddleDeck(UnorderedListADT<Riddles> allRiddles) {
        this.allRiddles = allRiddles;
        this.availableRiddles = new HelperArrayUnorderedList<>();
        this.usedRiddles = new ArrayUnorderedList<>();
        refillFromAll();
    }

    /**
     * Refills the available riddles from the full riddle list.
     */
    private void refillFromAll() {
        availableRiddles = new HelperArrayUnorderedList<>();
        usedRiddles = new ArrayUnorderedList<>();

        Iterator<Riddles> riddlesIterator = allRiddles.iterator();
        while (riddlesIterator.hasNext()) {
            availableRiddles.addToRear(riddlesIterator.next());
        }
    }

    /**
     * Returns a random unused riddle and marks it as used.
     *
     * @return a randomly selected riddle
     */
    public Riddles addRiddle() {
        if (availableRiddles.isEmpty()) {
            refillFromAll();
        }

        Riddles chosen = availableRiddles.removeRandom();
        usedRiddles.addToRear(chosen);

        return chosen;
    }

    /**
     * Checks if there are riddles available to draw.
     *
     * @return true if at least one riddle is available
     */
    public boolean hasAvailableRiddles() {
        return !availableRiddles.isEmpty();
    }
}
