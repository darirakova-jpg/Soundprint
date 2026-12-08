package reader;

import model.Song;
import model.ListeningEvent;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class CsvReader {

    public static List<Song> readSongs(String filename)
            throws IOException {

        List<Song> songs = new ArrayList<>();
        BufferedReader reader =
                new BufferedReader(new FileReader(filename));

        String line;

        reader.readLine(); // Skip header

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",", -1);

            String songId = parts[0];
            String title = parts[1];
            String artist = parts[2];

            String[] genreParts = parts[3].split(";");
            List<String> genres = new ArrayList<>();

            for (String genre : genreParts) {
                genres.add(genre.trim());
            }

            int durationMs = Integer.parseInt(parts[4]);

            Song song = new Song(
                    songId, title, artist, genres, durationMs
            );

            songs.add(song);
        }

        reader.close();

        return songs;
    }

    public static List<ListeningEvent> readHistory(
            String filename, List<Song> songs)
            throws IOException {

        List<ListeningEvent> history = new ArrayList<>();

        Map<String, Song> songMap = new HashMap<>();

        // Match each song ID to its Song object
        for (Song song : songs) {
            songMap.put(song.getSongId(), song);
        }

        BufferedReader reader =
                new BufferedReader(new FileReader(filename));

        String line;

        reader.readLine(); // Skip header

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",", -1);

            String songId = parts[0];
            LocalDateTime playedAt =
                    LocalDateTime.parse(parts[1]);

            Song song = songMap.get(songId);

            if (song != null) {
                ListeningEvent event =
                        new ListeningEvent(song, playedAt);

                history.add(event);
            }
        }

        reader.close();

        return history;
    }
}