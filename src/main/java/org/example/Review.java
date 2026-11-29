package org.example;

/** One logged rating; episode is null when the whole show was reviewed. */
record Review(int showId, String showName, String episode, int rating, String text, String date) {}