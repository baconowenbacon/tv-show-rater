package org.example;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/** The rate-and-review flow shared by the show screen and the episode screen. */
class ReviewPrompt {
    /** Pass episode = null to review the whole show. */
    static void rateAndSave(Scanner scanner, int showId, String showName, String episode) {
        int rating = Input.readInt(scanner, "Rating (1-5): ", 1, 5);
        System.out.print("Review (optional, press Enter to skip): ");
        String text = scanner.nextLine().trim();
        // ISO-8601 text sorts chronologically, which RecentReviewsScreen relies on.
        String timestamp = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        Storage.data.reviews.add(new Review(showId, showName, episode, rating, text, timestamp));
        Storage.save();
        System.out.println("Saved!");
    }
}
