# Soundprint

Soundprint is a Java desktop application that analyzes music listening patterns, with a focus on moods and how they change over time.

## What It Does

Soundprint explores the relationship between music preferences and emotional listening patterns.

The application analyzes song genres and listening history to:

- Calculate the distribution of listening moods
- Identify the most frequent listening mood
- Analyze genre preferences
- Find the most frequently played songs and artists
- Compare listening patterns across different time periods
- Visualize changes in mood and genre distribution

Soundprint uses a predefined sample dataset stored in CSV files. It does not currently connect to Spotify or retrieve actual user listening profiles.

The project is intended for music analysis and personal reflection, not for diagnosing or measuring mental health.

![Soundprint Dashboard](screenshot.png)

## How to Run It

### Requirements

- Java JDK 8 or newer
- Visual Studio Code or another Java-compatible development environment

### Compile and Run

1. Open the project folder.
2. Make sure the main folder contains:

   - `src/`
   - `data/`
   - `screenshot.png`

3. Open a terminal in the project directory.
4. Compile the Java files:

```sh
mkdir -p out
javac -d out src/model/*.java src/analysis/*.java src/reader/*.java src/ui/*.java src/Main.java
```

5. Run the application:

```sh
java -cp out Main
```

The Soundprint dashboard should open in a new window.

Keep the `data/` folder in the project directory because the application reads `songs.csv` and `history.csv` using relative file paths.

## What I'd Add Next

- Integration with Spotify listening history so users can analyze their own music data
- More detailed mood trends over longer periods of time