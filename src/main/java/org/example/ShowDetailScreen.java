package org.example;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** One show's details, with options to rate it, browse episodes, or save it to a list. */
class ShowDetailScreen implements Screen {
    private final JsonObject showJson;
    private final int id;
    private final String name;

    ShowDetailScreen(JsonObject showJson) {
        this.showJson = showJson;
        this.id = showJson.get("id").getAsInt();
        this.name = TvMazeClient.textOrNA(showJson, "name");
    }

    @Override
    public Screen show(Scanner scanner) {
        printDetails();
        System.out.println("\n1) Rate/review this show\n2) Browse episodes\n3) Add to watchlist\n4) Add to favorites\nb) Back");
        System.out.print("> ");

        switch (scanner.nextLine().trim().toLowerCase()) {
            case "1" -> ReviewPrompt.rateAndSave(scanner, id, name, null);
            case "2" -> {
                return new EpisodesScreen(showJson, this);
            }
            case "3" -> addToWatchlist();
            case "4" -> addToFavorites();
            case "b" -> {
                return new HomeScreen();
            }
            default -> System.out.println("Invalid choice.");
        }
        return this;
    }

    private void printDetails() {
        // The API can return rating and genres as null or missing, so check before reading.
        String rating = "N/A";
        if (showJson.has("rating") && showJson.get("rating").isJsonObject()) {
            rating = TvMazeClient.textOrNA(showJson.getAsJsonObject("rating"), "average");
        }
        List<String> genres = new ArrayList<>();
        if (showJson.has("genres") && showJson.get("genres").isJsonArray()) {
            showJson.getAsJsonArray("genres").forEach(genre -> genres.add(genre.getAsString()));
        }

        System.out.println("\n=== " + name + " ===");
        System.out.println("Premiered: " + TvMazeClient.textOrNA(showJson, "premiered"));
        System.out.println("Genres: " + String.join(", ", genres));
        System.out.println("TVmaze rating: " + rating);
        // TVmaze summaries contain HTML tags, which would print as clutter in a terminal.
        System.out.println(TvMazeClient.textOrNA(showJson, "summary").replaceAll("<[^>]+>", ""));
    }

    private void addToWatchlist() {
        UserData data = Storage.data;
        if (data.watchlist.stream().anyMatch(item -> item.showId() == id)) {
            System.out.println("Already on your watchlist.");
        } else {
            data.watchlist.add(new WatchItem(id, name));
            Storage.save();
            System.out.println("Added!");
        }
    }

    private void addToFavorites() {
        UserData data = Storage.data;
        if (data.favorites.stream().anyMatch(item -> item.showId() == id)) {
            System.out.println("Already a favorite.");
        } else if (data.favorites.size() >= UserData.MAX_FAVORITES) {
            System.out.println("Favorites are full (" + UserData.MAX_FAVORITES
                    + "). Remove one from your profile first.");
        } else {
            data.favorites.add(new WatchItem(id, name));
            Storage.save();
            System.out.println("Added to favorites!");
        }
    }
}