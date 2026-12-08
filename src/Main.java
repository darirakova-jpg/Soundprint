import model.ListeningEvent;
import analysis.GenreAnalyzer;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import analysis.MoodAnalyzer;
import javax.swing.SwingUtilities;
import ui.SoundprintDashboard;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SoundprintDashboard dashboard = new SoundprintDashboard();
            dashboard.setVisible(true);
        });
    }



    public static void displayPeriodAnalysis(
            String periodName,
            List<ListeningEvent> events,
            GenreAnalyzer genreAnalyzer,
            MoodAnalyzer moodAnalyzer) {

        System.out.println("\n" + periodName);
        System.out.println("Total listens: " + events.size());

        Map<String, Double> genres =
                genreAnalyzer.calculateGenreDistribution(events);

        System.out.println("Genre distribution:");

        for (String genre : genres.keySet()) {
            System.out.printf("%s: %.2f plays%n", genre, genres.get(genre));
        }

        Map<String, Integer> moods =
                moodAnalyzer.calculateMoodDistribution(events);

        Map<String, Double> percentages =
                moodAnalyzer.calculateMoodPercentages(moods);

        System.out.println("Mood distribution:");

        for (String mood : moods.keySet()) {
            System.out.printf(
                    "%s: %d plays (%.1f%%)%n",
                    mood,
                    moods.get(mood),
                    percentages.get(mood)
            );
        }
    }



    public static void printComparisonSummary(
        List<ListeningEvent> period1,
        List<ListeningEvent> period2,
        MoodAnalyzer moodAnalyzer,
        GenreAnalyzer genreAnalyzer) {

        System.out.println("\nCOMPARISON SUMMARY");
        System.out.println("------------------");

        // Compare total listening activity
        int listens1 = period1.size();
        int listens2 = period2.size();

        int listenChange = listens2 - listens1;

        if (listenChange > 0) {
            System.out.println(
                    "Listening activity increased by "
                    + listenChange + " plays.");
        } else if (listenChange < 0) {
            System.out.println(
                    "Listening activity decreased by "
                    + Math.abs(listenChange) + " plays.");
        } else {
            System.out.println("Listening activity stayed the same.");
        }

        // Compare melancholic listening
        Map<String, Integer> moods1 =
                moodAnalyzer.calculateMoodDistribution(period1);

        Map<String, Integer> moods2 =
                moodAnalyzer.calculateMoodDistribution(period2);

        Map<String, Double> percentages1 =
                moodAnalyzer.calculateMoodPercentages(moods1);

        Map<String, Double> percentages2 =
                moodAnalyzer.calculateMoodPercentages(moods2);

        if (!period1.isEmpty() && !period2.isEmpty()) {

            double melancholic1 =
                    percentages1.getOrDefault("Melancholic", 0.0);

            double melancholic2 =
                    percentages2.getOrDefault("Melancholic", 0.0);

            double moodChange = melancholic2 - melancholic1;

            System.out.printf(
                    "Melancholic listening changed by %.1f percentage points.%n",
                    moodChange
            );

            // Compare mood balance
            double range1 = calculateMoodRange(percentages1);
            double range2 = calculateMoodRange(percentages2);

            if (range2 < range1) {
                System.out.println(
                        "Your listening mood became more balanced.");
            } else if (range2 > range1) {
                System.out.println(
                        "Your listening mood became less balanced.");
            } else {
                System.out.println(
                        "Your listening mood balance stayed the same.");
            }
        } else {
                System.out.println(
                "Not enough listening data to compare mood changes.");
        }

        printBiggestGenreChange(period1, period2, genreAnalyzer);
    }


     public static void printBiggestGenreChange(
            List<ListeningEvent> period1,
            List<ListeningEvent> period2,
            GenreAnalyzer genreAnalyzer) {

        Map<String, Double> genres1 =
                genreAnalyzer.calculateGenreDistribution(period1);

        Map<String, Double> genres2 =
                genreAnalyzer.calculateGenreDistribution(period2);

        // Calculate total genre plays in each period
        double total1 = 0;
        double total2 = 0;

        for (double plays : genres1.values()) {
            total1 += plays;
        }

        for (double plays : genres2.values()) {
            total2 += plays;
        }

        if (total1 == 0 || total2 == 0) {
                System.out.println(
                "Not enough listening data to compare genre changes.");
                return;
        }

        // Collect all genres from both periods
        Set<String> allGenres = new TreeSet<>();

        allGenres.addAll(genres1.keySet());
        allGenres.addAll(genres2.keySet());

        double biggestChange = 0;

        Map<String, Double> changes = new java.util.LinkedHashMap<>();

        // Calculate percentage change for every genre
        for (String genre : allGenres) {

            double plays1 = genres1.getOrDefault(genre, 0.0);
            double plays2 = genres2.getOrDefault(genre, 0.0);

            double percentage1 = total1 == 0
                    ? 0 : (plays1 / total1) * 100;

            double percentage2 = total2 == 0
                    ? 0 : (plays2 / total2) * 100;

            double change = percentage2 - percentage1;

            changes.put(genre, change);

            if (Math.abs(change) > biggestChange) {
                biggestChange = Math.abs(change);
            }
        }

        System.out.println("\nBIGGEST GENRE CHANGES:");

        if (biggestChange < 0.01) {
            System.out.println("Your genre distribution stayed the same.");
            return;
        }

        // Display all genres tied for the biggest change
        for (String genre : changes.keySet()) {

            double change = changes.get(genre);

            if (Math.abs(Math.abs(change) - biggestChange) < 0.01) {

                String direction = change > 0
                        ? "increased" : "decreased";

                System.out.printf(
                        "%s %s by %.1f percentage points.%n",
                        genre,
                        direction,
                        Math.abs(change)
                );
            }
        }
    }


    // Calculates the difference between the highest
    // and lowest mood percentages
    public static double calculateMoodRange(
            Map<String, Double> percentages) {

        double highest = 0;
        double lowest = 100;

        for (double percentage : percentages.values()) {

            if (percentage > highest) {
                highest = percentage;
            }

            if (percentage < lowest) {
                lowest = percentage;
            }
        }

        return highest - lowest;
    }

}