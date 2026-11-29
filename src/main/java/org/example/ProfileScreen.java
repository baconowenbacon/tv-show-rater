package org.example;

import java.util.Scanner;

/** Summary stats plus the user's favorite shows. */
class ProfileScreen implements Screen {
    @Override
    public Screen show(Scanner scanner) {
        UserData data = Storage.data;
        System.out.println("\n=== MY PROFILE ===");
        System.out.println("Reviews logged: " + data.reviews.size());
        System.out.println("Watchlist size: " + data.watchlist.size());
        System.out.println("\nFavorite shows (" + data.favorites.size() + "/" + UserData.MAX_FAVORITES + "):");
        if (data.favorites.isEmpty()) {
            System.out.println("  None yet. Open a show and choose 'Add to favorites'.");
        }
        SavedShowList.printNumbered(data.favorites);
        return SavedShowList.promptAndHandle(scanner, data.favorites, this);
    }
}
