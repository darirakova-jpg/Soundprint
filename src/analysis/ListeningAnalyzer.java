package analysis;

import model.ListeningEvent;
import model.Song;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Collections;

public class ListeningAnalyzer {

    public Map<String, Integer> calculateTopSongs(
            List<ListeningEvent> listeningHistory) {

        Map<String, Integer> songPlays = new HashMap<>();

        // Count plays for each song
        for (ListeningEvent event : listeningHistory) {

            Song song = event.getSong();

            String songName =
                    song.getTitle() + " - " + song.getArtist();

            songPlays.put(
                    songName,
                    songPlays.getOrDefault(songName, 0) + 1
            );
        }

        return getTopFive(songPlays);
    }

    public Map<String, Integer> calculateTopArtists(
            List<ListeningEvent> listeningHistory) {

        Map<String, Integer> artistPlays = new HashMap<>();

        // Count plays for each artist
        for (ListeningEvent event : listeningHistory) {

            String artist = event.getSong().getArtist();

            artistPlays.put(
                    artist,
                    artistPlays.getOrDefault(artist, 0) + 1
            );
        }

        return getTopFive(artistPlays);
    }

    // Sort results and return the top five
    private Map<String, Integer> getTopFive(
            Map<String, Integer> results) {

        List<Map.Entry<String, Integer>> entries =
                new ArrayList<>(results.entrySet());

        // Sort from highest to lowest
        Collections.sort(entries, (a, b) ->
                b.getValue().compareTo(a.getValue())
        );

        Map<String, Integer> topFive = new LinkedHashMap<>();

        int count = 0;

        for (Map.Entry<String, Integer> entry : entries) {

            if (count == 5) {
                break;
            }

            topFive.put(entry.getKey(), entry.getValue());
            count++;
        }

        return topFive;
    }
}