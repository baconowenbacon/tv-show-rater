# Showboxd

A command-line app for logging, rating, and reviewing TV shows, like Letterboxd but for TV and run from the terminal.

## The Problem

People who watch a lot of TV have no quick, lightweight way to keep track of
what they've watched, what they thought of it, and what they want to watch
next. Showboxd aims to be that tool: search for any show, rate and review
shows and individual episodes, keep a watchlist, and highlight favorites, with
no account, website, or GUI needed. Everything is saved locally.

## How It Works

![System diagram](docs/system-diagram.svg)

The app is a loop of text "screens." Each screen prints a menu, reads what the
user types, and returns the next screen to show. The loop in `Main` runs until a
screen returns `null` (quit).

- **Screens** (`HomeScreen`, `SearchScreen`, `ShowDetailScreen`,
  `EpisodesScreen`, `RecentReviewsScreen`, `WatchlistScreen`, `ProfileScreen`)
  handle menus and input only.
- **TvMazeClient** is the only class that talks to the network. It calls the
  TVmaze API, which also does the search matching and ranking.
- **Storage** loads and saves the user's reviews, watchlist, and favorites to
  `showboxd.json` using Gson. It saves after every change, so quitting or
  crashing never loses work.
- **SavedShowList** holds the open/remove logic shared by the watchlist and
  profile screens, since the two behave identically.

## Tech Stack

- **Language:** Java (JDK 17 or newer)
- **Build tool:** Maven (via the included Maven wrapper)
- **Libraries:** Gson 2.11.0 (JSON parsing and saving), `java.net.http.HttpClient` (built into the JDK)
- **External API:** [TVmaze](https://www.tvmaze.com/api) (free, no API key)
- **Data storage:** a local JSON file, `showboxd.json`, created in the folder you run the app from

## Setup and Run

**1. Install a JDK (17 or newer).** Check with:

    java -version

If it's missing or older than 17, install one from https://adoptium.net.
Maven does not need to be installed; the project includes a Maven wrapper.

**2. Clone the repo:**

    git clone https://github.com/baconowenbacon/tv-show-rater.git
    cd tv-show-rater

**3. Run it:**

    ./mvnw compile exec:java

On Windows use `mvnw.cmd compile exec:java`. If you have Maven installed,
`mvn compile exec:java` also works. The first run downloads Maven and Gson, so
it takes a minute. You need an internet connection to search.

**4. Use it.** Type the number or letter shown next to an option and press
Enter. `b` goes back, and `q` on the home screen quits.

### Example session

(Lines starting with `>` are what the user types.)

```
=== SHOWBOXD ===
1) Search shows
2) My recent reviews
3) My watchlist
4) My profile
q) Quit
> 1

Search title (or 'b' to go back): breaking bad
1) Breaking Bad (2008)
2) Breaking Bad: Original Minisodes (2009)
Pick a show (1-2, or b to go back): 1

=== Breaking Bad ===
Premiered: 2008-01-20
Genres: Drama, Crime, Thriller
TVmaze rating: 9.2
...

1) Rate/review this show
2) Browse episodes
3) Add to watchlist
4) Add to favorites
b) Back
> 1
Rating (1-5): 5
Review (optional, press Enter to skip): Incredible finale.
Saved!
```

Viewing recent reviews afterward:

```
=== MY RECENT REVIEWS ===

2026-11-29 21:14:03 | Breaking Bad
  Rating: 5/5  "Incredible finale."
```

### Menu reference

| Screen | What you can do |
|---|---|
| Home | Search shows, view recent reviews, open watchlist, open profile, quit (`q`) |
| Search | Enter a title, pick a result by number (`b` to go back) |
| Show detail | Rate/review, browse episodes, add to watchlist, add to favorites, back (`b`) |
| Episodes | Choose a season, then an episode to rate (`b` goes back at each prompt) |
| Recent reviews | Your 10 latest reviews, newest first |
| Watchlist | Open a show by number, or remove with `r` + number (e.g. `r2`) |
| Profile | Review and watchlist counts, favorites (up to 5), open or remove one |

## Project Structure

All source is in `src/main/java/org/example/`:

- `Main.java` - entry point and main loop
- `Screen.java` - interface every screen implements
- `*Screen.java` - one class per screen
- `SavedShowList.java` - logic shared by watchlist and profile
- `TvMazeClient.java` - all TVmaze API calls
- `Storage.java` - loads and saves `showboxd.json`
- `UserData.java`, `Review.java`, `WatchItem.java` - data model
- `Input.java`, `ReviewPrompt.java` - input validation and the shared rating flow

## Roadmap

**MVP**
- [x] Project skeleton and main menu
- [x] Search for TV shows (TVmaze API)
- [x] Show detail screen
- [x] Rate and review shows and individual episodes
- [x] View recent reviews, sorted by date
- [x] Watchlist (add, open, remove)
- [x] Save and load everything in a JSON file
- [x] Input validation and error handling (bad input, no network, missing file)

**Schedule (V2.0+)**
- [x] Pick favorite shows to display on profile (built on the `feature/favorites` branch, merged into `main`)
- [ ] See other users' profiles and reviews
- [ ] Sort other users' reviews by criteria

**Cleanup**
- [x] Split the code into focused classes, with comments explaining why
- [x] Fresh-clone test of the setup instructions

**Cut**
- Searching for actors, per-season ratings, search by anything other than title,
  popular shows, following users, muting users

## What Changed Between Ideation and Implementation

- Ratings apply to whole shows and individual episodes. Per-season ratings
  were cut, though you pick a season to browse its episodes.
- The app is single-user and local, so profiles for other users were deferred.
- The profile shows only your own favorites and stats.

## Known Limitations

- Single local user, no accounts
- Episodes without a number (specials) display as "N/A"
- Search and episode lists need an internet connection
- Only the first 10 search results are shown

## Demo

Video walkthrough: https://youtu.be/-sTMSBulRwk

## Credits

TV data provided by [TVmaze](https://www.tvmaze.com), licensed CC BY-SA.