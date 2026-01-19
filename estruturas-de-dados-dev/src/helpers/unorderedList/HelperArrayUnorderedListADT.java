package helpers.unorderedList;

import collections.lists.adt.UnorderedListADT;

public interface HelperArrayUnorderedListADT<T> extends UnorderedListADT<T> {
    T removeRandom();
    T getRandom();
}