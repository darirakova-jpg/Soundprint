package analysis;

import model.ListeningEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeriodAnalyzer {

    public static List<ListeningEvent> filterByPeriod(
            List<ListeningEvent> history,
            LocalDate startDate,
            LocalDate endDate) {

        List<ListeningEvent> periodEvents = new ArrayList<>();

        for (ListeningEvent event : history) {

            LocalDate playedDate = event.getPlayedAt().toLocalDate();

            if (!playedDate.isBefore(startDate)
                    && !playedDate.isAfter(endDate)) {

                periodEvents.add(event);
            }
        }

        return periodEvents;
    }

    public static int calculateListeningChange(
            List<ListeningEvent> firstPeriod,
            List<ListeningEvent> secondPeriod) {

        return secondPeriod.size() - firstPeriod.size();
    }

    public static Map<String, Double> calculateGenrePercentageChanges(
            List<ListeningEvent> firstPeriod,
            List<ListeningEvent> secondPeriod) {

        GenreAnalyzer analyzer = new GenreAnalyzer();
        Map<String, Double> firstGenres =
                analyzer.calculateGenreDistribution(firstPeriod);
        Map<String, Double> secondGenres =
                analyzer.calculateGenreDistribution(secondPeriod);

        double firstTotal = totalGenrePlays(firstGenres);
        double secondTotal = totalGenrePlays(secondGenres);
        Map<String, Double> changes = new LinkedHashMap<>();

        if (firstTotal == 0 || secondTotal == 0) {
            return changes;
        }

        Set<String> allGenres = new TreeSet<>();
        allGenres.addAll(firstGenres.keySet());
        allGenres.addAll(secondGenres.keySet());

        for (String genre : allGenres) {
            double firstShare = firstGenres.getOrDefault(genre, 0.0)
                    * 100.0 / firstTotal;
            double secondShare = secondGenres.getOrDefault(genre, 0.0)
                    * 100.0 / secondTotal;
            changes.put(genre, secondShare - firstShare);
        }

        return changes;
    }

    public static Map<String, Double> calculateMoodPercentageChanges(
            List<ListeningEvent> firstPeriod,
            List<ListeningEvent> secondPeriod) {

        MoodAnalyzer analyzer = new MoodAnalyzer();
        Map<String, Double> firstMoods = analyzer.calculateMoodPercentages(
                analyzer.calculateMoodDistribution(firstPeriod));
        Map<String, Double> secondMoods = analyzer.calculateMoodPercentages(
                analyzer.calculateMoodDistribution(secondPeriod));
        Map<String, Double> changes = new LinkedHashMap<>();

        if (firstPeriod.isEmpty() || secondPeriod.isEmpty()) {
            return changes;
        }

        Set<String> allMoods = new TreeSet<>();
        allMoods.addAll(firstMoods.keySet());
        allMoods.addAll(secondMoods.keySet());

        for (String mood : allMoods) {
            changes.put(mood, secondMoods.getOrDefault(mood, 0.0)
                    - firstMoods.getOrDefault(mood, 0.0));
        }

        return changes;
    }

    private static double totalGenrePlays(Map<String, Double> genrePlays) {
        double total = 0;
        for (double plays : genrePlays.values()) {
            total += plays;
        }
        return total;
    }
}