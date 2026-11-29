package org.example;

import java.util.Comparator;
import java.util.Scanner;

/** The user's 10 most recent reviews, newest first. */
class RecentReviewsScreen implements Screen {
    private static final int LIMIT = 10;

    @Override
    public Screen show(Scanner scanner) {
        System.out.println("\n=== MY RECENT REVIEWS ===");
        if (Storage.data.reviews.isEmpty()) System.out.println("No reviews yet.");

        // Timestamps are ISO-8601 strings, which sort chronologically as plain text, so no date parsing is needed.
        Storage.data.reviews.stream()
                .sorted(Comparator.comparing(Review::date).reversed())
                .limit(LIMIT)
                .forEach(review -> {
                    String episode = review.episode() != null ? " - " + review.episode() : "";
                    System.out.println("\n" + review.date().replace('T', ' ') + " | " + review.showName() + episode);
                    // Text can be null if the save file was edited by hand.
                    boolean hasText = review.text() != null && !review.text().isEmpty();
                    System.out.println("  Rating: " + review.rating() + "/5"
                            + (hasText ? "  \"" + review.text() + "\"" : ""));
                });

        System.out.print("\nPress Enter to go back...");
        scanner.nextLine();
        return new HomeScreen();
    }
}
