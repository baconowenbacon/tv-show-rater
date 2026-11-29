package org.example;

import java.util.Scanner;

/** Main menu leading to every other screen. */
class HomeScreen implements Screen {
    @Override
    public Screen show(Scanner scanner) {
        System.out.println("\n=== SHOWBOXD ===");
        System.out.println("1) Search shows\n2) My recent reviews\n3) My watchlist\n4) My profile\nq) Quit");
        System.out.print("> ");
        return switch (scanner.nextLine().trim().toLowerCase()) {
            case "1" -> new SearchScreen();
            case "2" -> new RecentReviewsScreen();
            case "3" -> new WatchlistScreen();
            case "4" -> new ProfileScreen();
            case "q" -> null;
            default -> {
                System.out.println("Invalid choice.");
                yield this;
            }
        };
    }
}
