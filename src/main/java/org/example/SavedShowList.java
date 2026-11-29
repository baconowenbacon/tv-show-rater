package org.example;

import java.util.List;
import java.util.Scanner;

/**
 * Input handling shared by the watchlist and profile screens. Their behavior is
 * identical, so one copy means a bug fix only has to be made once.
 */
class SavedShowList {
    static void printNumbered(List<WatchItem> items) {
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ") " + items.get(i).showName());
        }
    }

    /** Handles a number (open), "r" + number (remove), or "b". Returning {@code self} redisplays the same screen. */
    static Screen promptAndHandle(Scanner scanner, List<WatchItem> items, Screen self) {
        System.out.println("\nEnter a number to open a show, 'r' + number to remove (e.g. r2), or b to go back.");
        System.out.print("> ");
        String command = scanner.nextLine().trim().toLowerCase();
        if (command.equals("b")) return new HomeScreen();

        try {
            if (command.startsWith("r")) {
                items.remove(Integer.parseInt(command.substring(1).trim()) - 1);
                Storage.save();
            } else {
                int showId = items.get(Integer.parseInt(command) - 1).showId();
                return new ShowDetailScreen(TvMazeClient.getShow(showId));
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("Invalid choice.");
        } catch (Exception e) {
            // Only the network call can reach here; the saved list itself is untouched.
            System.out.println("Could not load that show (check your internet connection).");
        }
        return self;
    }
}
