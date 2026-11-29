package org.example;

import java.util.ArrayList;
import java.util.List;

/** Everything saved to disk. */
class UserData {
    /** Capped so the profile stays readable in a terminal. */
    static final int MAX_FAVORITES = 5;

    List<Review> reviews = new ArrayList<>();
    List<WatchItem> watchlist = new ArrayList<>();
    List<WatchItem> favorites = new ArrayList<>();
}
