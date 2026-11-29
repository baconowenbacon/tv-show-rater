package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/** Reads and writes the user's data as showboxd.json. */
class Storage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Path.of("showboxd.json");

    static UserData data = new UserData();

    /** A missing file means a first run; a corrupt file prints a warning and starts empty instead of crashing. */
    static void load() {
        try {
            if (Files.exists(FILE)) {
                UserData loaded = GSON.fromJson(Files.readString(FILE), UserData.class);
                if (loaded != null) data = loaded;
                // Gson leaves a list null if the file predates it (e.g. saved before favorites existed).
                if (data.reviews == null) data.reviews = new ArrayList<>();
                if (data.watchlist == null) data.watchlist = new ArrayList<>();
                if (data.favorites == null) data.favorites = new ArrayList<>();
            }
        } catch (Exception e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

    /** Called after every change so a quit or crash never loses work. */
    static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }
}