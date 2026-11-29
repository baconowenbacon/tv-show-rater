package org.example;
import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Main {
    // ---------- Data ----------
    record Review(int showId, String showName, String episode, int rating, String text, String date) {}
    record WatchItem(int showId, String showName) {}
    static final int MAX_FAVORITES = 5;   // keeps the profile short and readable
    static class UserData {
        List<Review> reviews = new ArrayList<>();
        List<WatchItem> watchlist = new ArrayList<>();
        List<WatchItem> favorites = new ArrayList<>();   // shown on the profile screen
    }

    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final Path FILE = Path.of("showboxd.json");
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static UserData data = new UserData();

    static void load() {
        try {
            if (Files.exists(FILE)) {
                UserData loaded= GSON.fromJson(Files.readString(FILE), UserData.class);
                if (loaded != null) data = loaded;
                if (data.favorites == null) data.favorites = new ArrayList<>();
            }
        } catch (Exception e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

    static void save() {
        try { Files.writeString(FILE, GSON.toJson(data)); }
        catch (IOException e) { System.out.println("Could not save: " + e.getMessage()); }
    }

    // ---------- API + helpers ----------
    static JsonElement get(String url) throws Exception {
        HttpResponse<String> res = HTTP.send(
                HttpRequest.newBuilder(URI.create(url)).build(),
                HttpResponse.BodyHandlers.ofString());
        return JsonParser.parseString(res.body());
    }

    static String str(JsonObject json, String key) {
        JsonElement value = json.get(key);
        return (value == null || value.isJsonNull()) ? "N/A" : value.getAsString();
    }

    static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(in.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) {}
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    static void rateAndSave(Scanner in, int showId, String showName, String episode) {
        int rating = readInt(in, "Rating (1-5): ", 1, 5);
        System.out.print("Review (optional, press Enter to skip): ");
        String text = in.nextLine().trim();
        data.reviews.add(new Review(showId, showName, episode, rating, text,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString()));
        save();
        System.out.println("Saved!");
    }

    // ---------- Screens ----------
    interface Screen { Screen show(Scanner in); }

    static class HomeScreen implements Screen {
        public Screen show(Scanner in) {
            System.out.println("\n=== SHOWBOXD ===");
            System.out.println("1) Search shows\n2) My recent reviews\n3) My watchlist\n4) My profile\nq) Quit");
            System.out.print("> ");
            return switch (in.nextLine().trim().toLowerCase()) {
                case "1" -> new SearchScreen();
                case "2" -> new RecentReviewsScreen();
                case "3" -> new WatchlistScreen();
                case "4" -> new ProfileScreen();
                case "q" -> null;
                default -> { System.out.println("Invalid choice."); yield this; }
            };
        }
    }

    static class SearchScreen implements Screen {
        public Screen show(Scanner in) {
            System.out.print("\nSearch title (or 'b' to go back): ");
            String query = in.nextLine().trim();
            if (query.equalsIgnoreCase("b")) return new HomeScreen();
            if (query.isEmpty()) return this;
            try {
                JsonArray results = get("https://api.tvmaze.com/search/shows?q="
                        + URLEncoder.encode(query, StandardCharsets.UTF_8)).getAsJsonArray();
                if (results.isEmpty()) { System.out.println("No results."); return this; }
                int resultCount = Math.min(results.size(), 10);
                for (int i = 0; i < resultCount; i++) {
                    JsonObject show = results.get(i).getAsJsonObject().getAsJsonObject("show");
                    String year = str(show, "premiered");
                    System.out.println((i + 1) + ") " + str(show, "name")
                            + (year.length() >= 4 ? " (" + year.substring(0, 4) + ")" : ""));
                }
                int pick = readInt(in, "Pick a show (0 to search again): ", 0, resultCount);
                if (pick == 0) return this;
                return new ShowDetailScreen(
                        results.get(pick - 1).getAsJsonObject().getAsJsonObject("show"));
            } catch (Exception e) {
                System.out.println("Search failed: " + e.getMessage());
                return this;
            }
        }
    }

    static class ShowDetailScreen implements Screen {
        final JsonObject showJson;
        ShowDetailScreen(JsonObject show) { this.showJson = show; }
        public Screen show(Scanner in) {
            int id = showJson.get("id").getAsInt();
            String name = str(showJson, "name");
            String rating = "N/A";
            if (showJson.has("rating") && showJson.get("rating").isJsonObject())
                rating = str(showJson.getAsJsonObject("rating"), "average");
            List<String> genres = new ArrayList<>();
            if (showJson.has("genres") && showJson.get("genres").isJsonArray())
                showJson.getAsJsonArray("genres").forEach(g -> genres.add(g.getAsString()));

            System.out.println("\n=== " + name + " ===");
            System.out.println("Premiered: " + str(showJson, "premiered"));
            System.out.println("Genres: " + String.join(", ", genres));
            System.out.println("TVmaze rating: " + rating);
            System.out.println(str(showJson, "summary").replaceAll("<[^>]+>", ""));
            System.out.println("\n1) Rate/review this show\n2) Browse episodes\n3) Add to watchlist\n4) Add to favorites\nb) Back");
            System.out.print("> ");
            switch (in.nextLine().trim().toLowerCase()) {
                case "1" -> rateAndSave(in, id, name, null);
                case "2" -> { return new EpisodesScreen(showJson, this); }
                case "3" -> {
                    if (data.watchlist.stream().anyMatch(w -> w.showId() == id))
                        System.out.println("Already on your watchlist.");
                    else { data.watchlist.add(new WatchItem(id, name)); save(); System.out.println("Added!"); }
                }
                case "4" -> {
                    if (data.favorites.stream().anyMatch(f -> f.showId() == id))
                        System.out.println("Already a favorite.");
                    else if (data.favorites.size() >= MAX_FAVORITES)
                        System.out.println("Favorites are full (" + MAX_FAVORITES + "). Remove one from your profile first.");
                    else {
                        data.favorites.add(new WatchItem(id, name));
                        save();
                        System.out.println("Added to favorites!");
                    }
                }
                case "b" -> { return new HomeScreen(); }
                default -> System.out.println("Invalid choice.");
            }
            return this;
        }
    }

    static class EpisodesScreen implements Screen {
        final JsonObject show; final Screen back;
        EpisodesScreen(JsonObject show, Screen back) { this.show = show; this.back = back; }

        public Screen show(Scanner in) {
            int id = show.get("id").getAsInt();
            String name = str(show, "name");
            try {
                JsonArray episodes = get("https://api.tvmaze.com/shows/" + id + "/episodes").getAsJsonArray();
                int maxSeason = 0;
                for (JsonElement e : episodes) maxSeason = Math.max(maxSeason, e.getAsJsonObject().get("season").getAsInt());
                int season = readInt(in, "\nSeason number (0 to go back): ", 0, maxSeason);
                if (season == 0) return back;

                List<JsonObject> seasonEpisodes = new ArrayList<>();
                for (JsonElement e : episodes) {
                    JsonObject episode = e.getAsJsonObject();
                    if (episode.get("season").getAsInt() == season) seasonEpisodes.add(episode);
                }
                for (int i = 0; i < seasonEpisodes.size(); i++)
                    System.out.println((i + 1) + ") E" + str(seasonEpisodes.get(i), "number") + " - " + str(seasonEpisodes.get(i), "name"));
                int pick = readInt(in, "Pick an episode to rate (0 to go back): ", 0, seasonEpisodes.size());
                if (pick == 0) return this;
                JsonObject ep = seasonEpisodes.get(pick - 1);
                rateAndSave(in, id, name, "S" + season + "E" + str(ep, "number") + " " + str(ep, "name"));
            } catch (Exception e) {
                System.out.println("Could not load episodes: " + e.getMessage());
                return back;
            }
            return this;
        }
    }

    static class RecentReviewsScreen implements Screen {
        public Screen show(Scanner in) {
            System.out.println("\n=== MY RECENT REVIEWS ===");
            if (data.reviews.isEmpty()) System.out.println("No reviews yet.");
            data.reviews.stream()
                    .sorted(Comparator.comparing(Review::date).reversed())
                    .limit(10)
                    .forEach(r -> {
                        System.out.println("\n" + r.date().replace('T', ' ') + " | " + r.showName()
                                + (r.episode() != null ? " - " + r.episode() : ""));
                        System.out.println("  Rating: " + r.rating() + "/5"
                                + ((r.text() == null || r.text().isEmpty()) ? "" : "  \"" + r.text() + "\""));
                    });
            System.out.print("\nPress Enter to go back...");
            in.nextLine();
            return new HomeScreen();
        }
    }

    static class WatchlistScreen implements Screen {
        public Screen show(Scanner in) {
            System.out.println("\n=== MY WATCHLIST ===");
            if (data.watchlist.isEmpty()) {
                System.out.print("Empty. Press Enter to go back...");
                in.nextLine();
                return new HomeScreen();
            }
            for (int i = 0; i < data.watchlist.size(); i++)
                System.out.println((i + 1) + ") " + data.watchlist.get(i).showName());
            System.out.println("Enter a number to open it, 'r' + number to remove (e.g. r2), or b to go back.");
            System.out.print("> ");
            String cmd = in.nextLine().trim().toLowerCase();
            if (cmd.equals("b")) return new HomeScreen();
            try {
                if (cmd.startsWith("r")) {
                    int idx = Integer.parseInt(cmd.substring(1).trim()) - 1;
                    data.watchlist.remove(idx);
                    save();
                } else {
                    int idx = Integer.parseInt(cmd) - 1;
                    int id = data.watchlist.get(idx).showId();
                    return new ShowDetailScreen(get("https://api.tvmaze.com/shows/" + id).getAsJsonObject());
                }
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid choice.");
            } catch (Exception e) {
                System.out.println("Could not load that show (check your internet connection).");
            }
            return this;
        }
    }
    /** Profile page: summary stats plus the user's favorite shows (up to MAX_FAVORITES). */
    static class ProfileScreen implements Screen {
        public Screen show(Scanner in) {
            System.out.println("\n=== MY PROFILE ===");
            System.out.println("Reviews logged: " + data.reviews.size());
            System.out.println("Watchlist size: " + data.watchlist.size());
            System.out.println("\nFavorite shows (" + data.favorites.size() + "/" + MAX_FAVORITES + "):");
            if (data.favorites.isEmpty())
                System.out.println("  None yet. Open a show and choose 'Add to favorites'.");
            for (int i = 0; i < data.favorites.size(); i++)
                System.out.println((i + 1) + ") " + data.favorites.get(i).showName());

            System.out.println("\nEnter a number to open a show, 'r' + number to remove (e.g. r2), or b to go back.");
            System.out.print("> ");
            String cmd = in.nextLine().trim().toLowerCase();
            if (cmd.equals("b")) return new HomeScreen();
            try {
                if (cmd.startsWith("r")) {
                    int idx = Integer.parseInt(cmd.substring(1).trim()) - 1;
                    data.favorites.remove(idx);
                    save();
                } else {
                    int idx = Integer.parseInt(cmd) - 1;
                    int id = data.favorites.get(idx).showId();
                    return new ShowDetailScreen(get("https://api.tvmaze.com/shows/" + id).getAsJsonObject());
                }
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Invalid choice.");
            } catch (Exception e) {
                System.out.println("Could not load that show (check your internet connection).");
            }
            return this;
        }
    }

    public static void main(String[] args) {
        load();
        Scanner in = new Scanner(System.in);
        Screen current = new HomeScreen();
        try {
            while (current != null) current = current.show(in);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
        System.out.println("Goodbye!");
    }
}
