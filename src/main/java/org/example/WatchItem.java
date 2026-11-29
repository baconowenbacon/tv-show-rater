package org.example;

/** A show saved in a list (watchlist or favorites). Only id and name are stored; details are refetched on open. */
record WatchItem(int showId, String showName) {}
