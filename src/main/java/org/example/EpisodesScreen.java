package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Lets the user pick a season, then an episode, and rate it. */
class EpisodesScreen implements Screen {
    private final JsonObject showJson;
    private final Screen back;   // the screen that opened this one

    EpisodesScreen(JsonObject showJson, Screen back) {
        this.showJson = showJson;
        this.back = back;
    }

    @Override
    public Screen show(Scanner scanner) {
        int id = showJson.get("id").getAsInt();
        String name = TvMazeClient.textOrNA(showJson, "name");
        try {
            // TVmaze has no per-season endpoint we need, so fetch everything once and filter locally.
            JsonArray allEpisodes = TvMazeClient.getEpisodes(id);
            int maxSeason = 0;
            for (JsonElement element : allEpisodes) {
                maxSeason = Math.max(maxSeason, element.getAsJsonObject().get("season").getAsInt());
            }
            if (maxSeason == 0) {
                System.out.println("No episodes found for this show.");
                return back;
            }

            int season = Input.readIntOrBack(scanner,
                    "\nSeason number (1-" + maxSeason + ", or b to go back): ", 1, maxSeason);
            if (season == Input.BACK) return back;

            List<JsonObject> seasonEpisodes = new ArrayList<>();
            for (JsonElement element : allEpisodes) {
                JsonObject episode = element.getAsJsonObject();
                if (episode.get("season").getAsInt() == season) seasonEpisodes.add(episode);
            }
            if (seasonEpisodes.isEmpty()) {
                System.out.println("No episodes in that season.");
                return this;
            }

            for (int i = 0; i < seasonEpisodes.size(); i++) {
                JsonObject episode = seasonEpisodes.get(i);
                System.out.println((i + 1) + ") E" + TvMazeClient.textOrNA(episode, "number")
                        + " - " + TvMazeClient.textOrNA(episode, "name"));
            }
            int pick = Input.readIntOrBack(scanner,
                    "Pick an episode to rate (1-" + seasonEpisodes.size() + ", or b to go back): ",
                    1, seasonEpisodes.size());
            if (pick == Input.BACK) return this;

            JsonObject chosen = seasonEpisodes.get(pick - 1);
            String label = "S" + season + "E" + TvMazeClient.textOrNA(chosen, "number")
                    + " " + TvMazeClient.textOrNA(chosen, "name");
            ReviewPrompt.rateAndSave(scanner, id, name, label);
        } catch (Exception e) {
            System.out.println("Could not load episodes: " + e.getMessage());
            return back;
        }
        return this;
    }
}
