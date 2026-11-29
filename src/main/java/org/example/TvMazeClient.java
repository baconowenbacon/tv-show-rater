package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** All TVmaze API calls live here so screens never deal with HTTP. */
class TvMazeClient {
    private static final String BASE_URL = "https://api.tvmaze.com";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private static JsonElement get(String url) throws Exception {
        HttpResponse<String> response = HTTP.send(
                HttpRequest.newBuilder(URI.create(url)).build(),
                HttpResponse.BodyHandlers.ofString());
        // Check the status first: an error response would otherwise fail later with a confusing JSON error.
        if (response.statusCode() != 200) {
            throw new IOException("TVmaze returned status " + response.statusCode());
        }
        return JsonParser.parseString(response.body());
    }

    /** Matching and ranking are delegated to TVmaze rather than reimplemented here. */
    static List<JsonObject> searchShows(String query) throws Exception {
        JsonArray results = get(BASE_URL + "/search/shows?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8)).getAsJsonArray();
        List<JsonObject> shows = new ArrayList<>();
        for (JsonElement result : results) {
            shows.add(result.getAsJsonObject().getAsJsonObject("show"));
        }
        return shows;
    }

    static JsonObject getShow(int showId) throws Exception {
        return get(BASE_URL + "/shows/" + showId).getAsJsonObject();
    }

    static JsonArray getEpisodes(int showId) throws Exception {
        return get(BASE_URL + "/shows/" + showId + "/episodes").getAsJsonArray();
    }

    /** TVmaze leaves fields null or absent (e.g. specials have no episode number), so default to "N/A". */
    static String textOrNA(JsonObject json, String key) {
        JsonElement value = json.get(key);
        return (value == null || value.isJsonNull()) ? "N/A" : value.getAsString();
    }
}