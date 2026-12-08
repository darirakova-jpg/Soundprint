package analysis;

import model.ListeningEvent;
import model.Song;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class GenreAnalyzer {

    public Map<String, Double> calculateGenreDistribution(
            List<ListeningEvent> listeningHistory) {

        Map<String, Double> genrePlays = new LinkedHashMap<>();

        for (ListeningEvent event : listeningHistory) {

            Song song = event.getSong();
            List<String> genres = song.getGenres();

            double playsPerGenre = 1.0 / genres.size();

            for (String genre : genres) {

                genrePlays.put(
                    genre,
                    genrePlays.getOrDefault(genre, 0.0) + playsPerGenre
                );
            }
        }

        return genrePlays;
    }
}