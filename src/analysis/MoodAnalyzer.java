package analysis;

import model.ListeningEvent;
import model.Song;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class MoodAnalyzer {

    public Map<String, Integer> calculateMoodDistribution(
            List<ListeningEvent> listeningHistory) {

        Map<String, Integer> moodPlays = new LinkedHashMap<>();

        // Initialize all four moods
        moodPlays.put("Melancholic", 0);
        moodPlays.put("Energetic", 0);
        moodPlays.put("Calm", 0);
        moodPlays.put("Uplifting", 0);

        // Analyze each listening event
        for (ListeningEvent event : listeningHistory) {

            Song song = event.getSong();

            String mood = determineMood(song);

            moodPlays.put(
                    mood,
                    moodPlays.getOrDefault(mood, 0) + 1
            );
        }

        return moodPlays;
    }

    // Determine the primary mood of a song
    private String determineMood(Song song) {

        List<String> genres = song.getGenres();

        for (String genre : genres) {

            if (genre.equalsIgnoreCase("Indie Pop")
                    || genre.equalsIgnoreCase("Alternative")) {

                return "Melancholic";

            } else if (genre.equalsIgnoreCase("Indie Rock")
                    || genre.equalsIgnoreCase("Alternative Rock")) {

                return "Energetic";

            } else if (genre.equalsIgnoreCase("Indie Folk")) {

                return "Calm";

            } else if (genre.equalsIgnoreCase("Pop")) {

                return "Uplifting";
            }
        }

        return "Unclassified";
    }

    // Calculate the percentage for each mood
   public Map<String, Double> calculateMoodPercentages(
            Map<String, Integer> moodPlays) {

        Map<String, Double> percentages = new HashMap<>();

        int totalPlays = 0;

        // Calculate total number of plays
        for (int plays : moodPlays.values()) {
            totalPlays += plays;
        }

        // Calculate percentage for each mood
        for (String mood : moodPlays.keySet()) {

            double percentage = 0;

            if (totalPlays > 0) {
                percentage =
                        (moodPlays.get(mood) * 100.0) / totalPlays;
            }

            percentages.put(mood, percentage);
        }

        return percentages;
    }

    // Find the dominant listening mood
    public String findDominantMood(
            Map<String, Integer> moodPlays) {

        String dominantMood = "None";
        int highestPlays = 0;

        for (String mood : moodPlays.keySet()) {

            if (moodPlays.get(mood) > highestPlays) {

                highestPlays = moodPlays.get(mood);
                dominantMood = mood;
            }
        }

        return dominantMood;
    }
}