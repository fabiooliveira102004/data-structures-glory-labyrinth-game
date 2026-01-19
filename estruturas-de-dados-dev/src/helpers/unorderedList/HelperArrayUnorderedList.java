package helpers.unorderedList;

import collections.lists.classes.arrayList.ArrayUnorderedList;

/**
 * Extension of ArrayUnorderedList with helper methods for random access and removal.
 */
public class HelperArrayUnorderedList<T> extends ArrayUnorderedList<T> implements HelperArrayUnorderedListADT<T> {

    /**
     * Removes and returns a random element from the list.
     *
     * @return a random element, or null if the list is empty
     */
    @Override
    public T removeRandom() {
        if (isEmpty()) {
            return null;
        }

        int index = (int) (Math.random() * count);

        T element = list[index];

        list[index] = list[count - 1];

        list[count - 1] = null;

        count--;

        modCount++;

        return element;
    }

    /**
     * Returns a random element from the list without removing it.
     *
     * @return a random element, or null if the list is empty
     */
    @Override
    public T getRandom() {
        if (isEmpty()) return null;

        int index = (int) (Math.random() * count);

        return list[index];
    }
}
