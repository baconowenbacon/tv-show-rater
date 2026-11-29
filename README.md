# Showboxd

A command-line app for logging, rating, and reviewing TV shows, inspired by
Letterboxd. You navigate text menus by typing numbers or letters, and shows
are found through the TVmaze search API.

## Problem Statement

People who watch a lot of TV have no quick, lightweight way to keep track of
what they've watched, what they thought of it, and what they want to watch
next. Showboxd lets a user search for any show, rate and review shows and
individual episodes, keep a watchlist, and highlight favorite shows, all from
the terminal.

## Features

- Menu-based navigation between screens
- Search for TV shows by title (TVmaze API)
- Rate and review shows and individual episodes (1-5 plus optional text)
- View your 10 most recent reviews, newest first
- Watchlist of shows to watch later
- Profile page with favorite shows (up to 5) and summary stats
- Reviews, watchlist, and favorites are saved to `showboxd.json` and reloaded
  on startup

## Requirements

- JDK 17 or newer (check with `java -version`)
- Internet connection (search and episode lists use the TVmaze API)
- Maven is optional: the included Maven wrapper downloads it for you

## Setup and Run

    git clone https://github.com/baconowenbacon/tv-show-rater.git
    cd tv-show-rater
    ./mvnw compile exec:java

On Windows, use `mvnw.cmd compile exec:java` instead.
If you already have Maven installed, `mvn compile exec:java` also works.

The first run downloads Gson (the JSON library) automatically. Type the number
or letter shown next to a menu option and press Enter. Press `q` on the home
screen to quit. Your data is saved to `showboxd.json` in the folder you ran the
command from.

## How to Use

| Screen | What you can do |
|---|---|
| Home | Search shows, view recent reviews, open watchlist, open profile, quit (`q`) |
| Search | Enter a title, then pick a result by number (0 to search again) |
| Show detail | Rate/review, browse episodes, add to watchlist, add to favorites, back (`b`) |
| Episodes | Choose a season number, then pick an episode to rate |
| Recent reviews | See your latest reviews, newest first |
| Watchlist | Open a show by number, or remove one with `r` + number (e.g. `r2`) |
| Profile | See review and watchlist counts, view favorites, open one by number, remove with `r` + number |

## Project Structure

- `src/main/java/Main.java` - entry point, screens, data model, and API calls
- `pom.xml` - Maven build file (Gson dependency, exec plugin)
- `showboxd.json` - created at runtime to store your data (not committed)

## Design Notes

- Each screen implements a `Screen` interface: it prints a menu, reads input,
  and returns the next screen. The main loop runs until a screen returns `null`.
- The search itself is done by the TVmaze API (a "delegate to a library/API"
  item on the Eisenhower chart). The app sends the query and displays results.
- Data is stored as JSON using Gson.

## Roadmap

**MVP (Do quadrant)**
- [x] Display a menu
- [x] Search for TV shows
- [x] Log and rate shows and episodes
- [x] See your own recent reviews by date
- [x] Make a watchlist for future shows
- [x] Save reviews and lists in a JSON file

**Schedule (V2.0+)**
- [x] Pick favorite shows to display on profile (built on `feature/favorites`, merged into `main`)
- [ ] See other users' profiles and reviews
- [ ] Sort other users' reviews by criteria

**Cut**
- Searching for actors, per-season ratings, search by something other than
  title, popular shows, following users, muting users

## What Changed Between Ideation and Implementation

- Ratings apply to whole shows and individual episodes. Per-season ratings
  were cut, but you pick a season number to browse its episodes.
- The app is single-user and local. Profiles for other users are deferred.
- The profile page shows your own favorites and stats only.

## Known Limitations

- Single local user, no accounts
- Episodes without a number (specials) display as "N/A"
- Search and episode lists need an internet connection
- Only the first 10 search results are shown

## Credits

TV data provided by [TVmaze](https://www.tvmaze.com), licensed CC BY-SA.