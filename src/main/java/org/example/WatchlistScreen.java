package org.example;

import java.util.Scanner;

/** Shows saved for later. */
class WatchlistScreen implements Screen {
    @Override
    public Screen show(Scanner scanner) {
        System.out.println("\n=== MY WATCHLIST ===");
        if (Storage.data.watchlist.isEmpty()) {
            System.out.print("Empty. Press Enter to go back...");
            scanner.nextLine();
            return new HomeScreen();
        }
        SavedShowList.printNumbered(Storage.data.watchlist);
        return SavedShowList.promptAndHandle(scanner, Storage.data.watchlist, this);
    }
}
