package org.example;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Scanner;

/** Searches TVmaze by title and lets the user pick a result. */
class SearchScreen implements Screen {
    private static final int MAX_RESULTS = 10;   // more than this scrolls off a terminal

    @Override
    public Screen show(Scanner scanner) {
        System.out.print("\nSearch title (or 'b' to go back): ");
        String query = scanner.nextLine().trim();
        if (query.equalsIgnoreCase("b")) return new HomeScreen();
        if (query.isEmpty()) return this;

        try {
            List<JsonObject> shows = TvMazeClient.searchShows(query);
            if (shows.isEmpty()) {
                System.out.println("No results.");
                return this;
            }
            int resultCount = Math.min(shows.size(), MAX_RESULTS);
            for (int i = 0; i < resultCount; i++) {
                JsonObject show = shows.get(i);
                String premiered = TvMazeClient.textOrNA(show, "premiered");
                String year = premiered.length() >= 4 ? " (" + premiered.substring(0, 4) + ")" : "";
                System.out.println((i + 1) + ") " + TvMazeClient.textOrNA(show, "name") + year);
            }
            int pick = Input.readIntOrBack(scanner,
                    "Pick a show (1-" + resultCount + ", or b to go back): ", 1, resultCount);
            if (pick == Input.BACK) return this;   // back to the search prompt
            return new ShowDetailScreen(shows.get(pick - 1));
        } catch (Exception e) {
            System.out.println("Search failed: " + e.getMessage());
            return this;
        }
    }
}
