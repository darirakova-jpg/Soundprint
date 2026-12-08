package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.SpinnerDateModel;
import analysis.GenreAnalyzer;
import analysis.ListeningAnalyzer;
import analysis.MoodAnalyzer;
import analysis.PeriodAnalyzer;
import model.ListeningEvent;
import model.Song;
import reader.CsvReader;

public class SoundprintDashboard extends JFrame {

    private static final Color BACKGROUND = new Color(22, 24, 25);
    private static final Color SIDEBAR = new Color(17, 19, 20);
    private static final Color SURFACE = new Color(31, 34, 35);
    private static final Color TEXT = new Color(239, 241, 235);
    private static final Color MUTED = new Color(151, 158, 151);
    private static final Color ACCENT = new Color(199, 243, 107);
        private static final Color ORANGE = new Color(239, 164, 91);
        private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pagePanel = new JPanel(pageLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
        private final GenreAnalyzer genreAnalyzer = new GenreAnalyzer();
        private final ListeningAnalyzer listeningAnalyzer = new ListeningAnalyzer();
        private final MoodAnalyzer moodAnalyzer = new MoodAnalyzer();
        private List<Song> songs = new ArrayList<>();
        private List<ListeningEvent> history = new ArrayList<>();
        private String loadError;
        private JSpinner firstStart;
        private JSpinner firstEnd;
        private JSpinner secondStart;
        private JSpinner secondEnd;

    public SoundprintDashboard() {
        super("Soundprint | Listening Analytics");
        loadData();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 680));
        setSize(1180, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildPages(), BorderLayout.CENTER);
        showPage("Overview");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(218, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 16, 20, 16));

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setOpaque(false);
        GridBagConstraints brandConstraints = new GridBagConstraints();
        brandConstraints.gridx = 0;
        brandConstraints.anchor = GridBagConstraints.WEST;
        brandConstraints.insets = new Insets(0, 0, 4, 0);

        JLabel title = new JLabel("SOUNDPRINT");
        title.setForeground(ACCENT);
        title.setFont(new Font("Avenir Next", Font.BOLD, 20));
        brandConstraints.gridy = 0;
        brand.add(title, brandConstraints);

        JLabel subtitle = new JLabel("LISTENING ANALYTICS");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Avenir Next", Font.PLAIN, 11));
        brandConstraints.gridy = 1;
        brand.add(subtitle, brandConstraints);

        JPanel navigation = new JPanel(new GridBagLayout());
        navigation.setOpaque(false);
        navigation.setBorder(BorderFactory.createEmptyBorder(36, 0, 0, 0));

        String[] pages = {"Overview", "Genres", "Moods", "Listening Trends"};
        GridBagConstraints navConstraints = new GridBagConstraints();
        navConstraints.gridx = 0;
        navConstraints.gridy = 0;
        navConstraints.weightx = 1;
        navConstraints.fill = GridBagConstraints.HORIZONTAL;
        navConstraints.insets = new Insets(0, 0, 7, 0);

        for (String page : pages) {
            JButton button = createNavigationButton(page);
            navigationButtons.put(page, button);
            button.addActionListener(event -> showPage(page));
            navigation.add(button, navConstraints);
            navConstraints.gridy++;
        }

        JLabel source = new JLabel(loadError == null
            ? "CSV DATA LOADED" : "DATA NEEDS ATTENTION", SwingConstants.LEFT);
        source.setForeground(MUTED);
        source.setFont(new Font("Avenir Next", Font.PLAIN, 11));

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navigation, BorderLayout.CENTER);
        sidebar.add(source, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavigationButton(String label) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Avenir Next", Font.PLAIN, 15));
        button.setForeground(MUTED);
        button.setBackground(SIDEBAR);
        button.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel buildPages() {
        pagePanel.setBackground(BACKGROUND);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(34, 38, 34, 38));

        pagePanel.add(buildOverview(), "Overview");
        pagePanel.add(buildGenres(), "Genres");
        pagePanel.add(buildMoods(), "Moods");
        pagePanel.add(buildTrends(), "Listening Trends");
        return pagePanel;
    }

    private void loadData() {
        try {
            songs = CsvReader.readSongs("data/songs.csv");
            history = CsvReader.readHistory("data/history.csv", songs);
        } catch (IOException | RuntimeException exception) {
            songs = new ArrayList<>();
            history = new ArrayList<>();
            loadError = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
        }
    }

    private JPanel buildOverview() {
        JPanel body = createBody();
        addLoadError(body);

        Map<String, Integer> topSongs = listeningAnalyzer.calculateTopSongs(history);
        Map<String, Integer> topArtists = listeningAnalyzer.calculateTopArtists(history);
        Map<String, Integer> moodPlays = moodAnalyzer.calculateMoodDistribution(history);
        Map<String, Double> moodPercentages =
                moodAnalyzer.calculateMoodPercentages(moodPlays);

        String dominantMood = history.isEmpty()
                ? "No listens yet" : moodAnalyzer.findDominantMood(moodPlays);
        body.add(sectionCard("MOOD DISTRIBUTION",
            moodOverviewPanel(dominantMood, moodPlays, moodPercentages)));
        body.add(Box.createRigidArea(new Dimension(0, 14)));
        body.add(sectionCard("LISTENING PATTERN",
            moodPatternPanel(dominantMood, moodPlays, moodPercentages)));
        body.add(Box.createRigidArea(new Dimension(0, 14)));

        JPanel metrics = new JPanel(new GridLayout(2, 2, 12, 12));
        metrics.setOpaque(false);
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        metrics.add(metricCard("TOTAL PLAYS", Integer.toString(history.size()),
            "listening events recorded", ACCENT));
        metrics.add(metricCard("SONGS IN LIBRARY", Integer.toString(songs.size()),
            "tracks in the CSV", new Color(109, 157, 191)));
        metrics.add(metricCard("TOP SONG", firstKey(topSongs, "No plays yet"),
            playLabel(firstValue(topSongs)), ORANGE));
        metrics.add(metricCard("TOP ARTIST", firstKey(topArtists, "No plays yet"),
            playLabel(firstValue(topArtists)), new Color(164, 135, 231)));
        body.add(metrics);
        body.add(Box.createRigidArea(new Dimension(0, 14)));

        JPanel rankings = createBody();
        rankings.setAlignmentX(Component.LEFT_ALIGNMENT);
        rankings.add(sectionCard("TOP SONGS", rankedList(topSongs)));
        rankings.add(Box.createRigidArea(new Dimension(0, 14)));
        rankings.add(sectionCard("TOP ARTISTS", rankedList(topArtists)));
        body.add(rankings);

        return createPage("OVERVIEW", "Mood patterns, in focus", body);
    }

    private JPanel moodOverviewPanel(String dominantMood,
            Map<String, Integer> moodPlays, Map<String, Double> moodPercentages) {
        JPanel panel = new JPanel(new BorderLayout(16, 10));
        panel.setOpaque(false);
        if (history.isEmpty()) {
            panel.add(emptyState("No listening events to analyze."), BorderLayout.CENTER);
            return panel;
        }

        int dominantPlays = moodPlays.getOrDefault(dominantMood, 0);
        double dominantShare = moodPercentages.getOrDefault(dominantMood, 0.0);
        JPanel dominant = new JPanel(new BorderLayout(12, 0));
        dominant.setOpaque(false);
        JLabel mood = new JLabel(dominantMood);
        mood.setForeground(AnalyticsCharts.moodColor(dominantMood));
        mood.setFont(new Font("Avenir Next", Font.BOLD, 28));
        JLabel share = new JLabel(String.format("%.1f%%  /  %s",
                dominantShare, playLabel(dominantPlays)));
        share.setForeground(TEXT);
        share.setFont(new Font("Avenir Next", Font.BOLD, 17));
        JLabel context = new JLabel("Most common mood in this listening history");
        context.setForeground(MUTED);
        context.setFont(new Font("Avenir Next", Font.PLAIN, 12));
        JPanel labels = new JPanel(new GridLayout(3, 1, 0, 3));
        labels.setOpaque(false);
        labels.add(mood);
        labels.add(share);
        labels.add(context);
        dominant.add(labels, BorderLayout.CENTER);
        panel.add(dominant, BorderLayout.NORTH);

        JPanel distribution = new JPanel(new BorderLayout(12, 0));
        distribution.setOpaque(false);
        JComponent donut = AnalyticsCharts.moodDonut(moodPercentages, history.size());
        donut.setPreferredSize(new Dimension(230, 230));
        distribution.add(donut, BorderLayout.WEST);
        distribution.add(moodLegend(moodPlays, moodPercentages, dominantMood),
                BorderLayout.CENTER);
        panel.add(distribution, BorderLayout.CENTER);
        return panel;
    }

    private JPanel moodPatternPanel(String dominantMood,
            Map<String, Integer> moodPlays, Map<String, Double> moodPercentages) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        if (history.isEmpty()) {
            JLabel empty = new JLabel("Mood patterns will appear when listening events are available.");
            empty.setForeground(MUTED);
            empty.setFont(new Font("Avenir Next", Font.PLAIN, 13));
            panel.add(empty, BorderLayout.CENTER);
            return panel;
        }

        JLabel lead = new JLabel(String.format("%s appears most often at %.1f%%.",
                dominantMood, moodPercentages.getOrDefault(dominantMood, 0.0)));
        lead.setForeground(TEXT);
        lead.setFont(new Font("Avenir Next", Font.BOLD, 15));
        long representedMoods = moodPlays.values().stream().filter(plays -> plays > 0).count();
        JLabel detail = new JLabel("Your history includes " + representedMoods
                + " of the analyzed mood categories.");
        detail.setForeground(MUTED);
        detail.setFont(new Font("Avenir Next", Font.PLAIN, 12));
        panel.add(lead, BorderLayout.NORTH);
        panel.add(detail, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildGenres() {
        JPanel body = createBody();
        addLoadError(body);
        Map<String, Double> genrePlays = genreAnalyzer.calculateGenreDistribution(history);

        if (genrePlays.isEmpty()) {
            body.add(emptyState("No genre plays are available for this history."));
        } else {
            body.add(sectionCard("GENRE DISTRIBUTION",
                    AnalyticsCharts.genreBars(genrePlays)));
        }
        return createPage("GENRES", "The sounds you return to", body);
    }

    private JPanel buildMoods() {
        JPanel body = createBody();
        addLoadError(body);
        Map<String, Integer> moodPlays = moodAnalyzer.calculateMoodDistribution(history);
        Map<String, Double> moodPercentages = moodAnalyzer.calculateMoodPercentages(moodPlays);

        if (history.isEmpty()) {
            body.add(emptyState("No listening events to classify yet."));
        } else {
            String dominantMood = moodAnalyzer.findDominantMood(moodPlays);
            JPanel details = new JPanel(new BorderLayout(18, 0));
            details.setOpaque(false);
            JComponent donut = AnalyticsCharts.moodDonut(moodPercentages, history.size());
            donut.setPreferredSize(new Dimension(300, 300));
            details.add(donut, BorderLayout.WEST);
            details.add(moodLegend(moodPlays, moodPercentages, dominantMood), BorderLayout.CENTER);
            body.add(sectionCard("MOOD DISTRIBUTION", details));
            body.add(Box.createRigidArea(new Dimension(0, 14)));
            body.add(sectionCard("A LOOK AT THIS DISTRIBUTION",
                    moodInterpretationPanel(moodPlays, moodPercentages)));
        }
        return createPage("MOODS", "Mood patterns across your listening", body);
    }

    private JPanel moodInterpretationPanel(Map<String, Integer> moodPlays,
            Map<String, Double> moodPercentages) {
        List<Map.Entry<String, Integer>> rankedMoods = new ArrayList<>();
        for (Map.Entry<String, Integer> mood : moodPlays.entrySet()) {
            if (mood.getValue() > 0) {
                rankedMoods.add(mood);
            }
        }
        rankedMoods.sort((first, second) ->
                Integer.compare(second.getValue(), first.getValue()));

        String interpretation = String.format("%s is the most represented mood at %.1f%%.",
                rankedMoods.get(0).getKey(),
                moodPercentages.getOrDefault(rankedMoods.get(0).getKey(), 0.0));
        if (rankedMoods.size() > 1) {
            String nextMood = rankedMoods.get(1).getKey();
            interpretation += String.format(" %s follows at %.1f%%.", nextMood,
                    moodPercentages.getOrDefault(nextMood, 0.0));
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel description = new JLabel("<html><div style='width:420px'>"
                + interpretation + "</div></html>");
        description.setForeground(TEXT);
        description.setFont(new Font("Avenir Next", Font.PLAIN, 18));
        panel.add(description, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTrends() {
        JPanel body = createBody();
        addLoadError(body);

        LocalDate[] periods = defaultPeriods();
        firstStart = datePicker(periods[0]);
        firstEnd = datePicker(periods[1]);
        secondStart = datePicker(periods[2]);
        secondEnd = datePicker(periods[3]);

        JPanel controls = new JPanel(new BorderLayout(12, 10));
        controls.setOpaque(false);
        JPanel ranges = new JPanel(new GridLayout(1, 2, 12, 0));
        ranges.setOpaque(false);
        ranges.add(rangeControls("PERIOD A", firstStart, firstEnd));
        ranges.add(rangeControls("PERIOD B", secondStart, secondEnd));
        controls.add(ranges, BorderLayout.CENTER);

        JButton compareButton = new JButton("Compare periods");
        compareButton.setFont(new Font("Avenir Next", Font.BOLD, 15));
        compareButton.setForeground(new Color(24, 28, 22));
        compareButton.setBackground(ACCENT);
        compareButton.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        compareButton.setOpaque(true);
        compareButton.setContentAreaFilled(true);
        compareButton.setBorderPainted(false);
        compareButton.setFocusPainted(false);
        compareButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(compareButton);
        controls.add(buttonRow, BorderLayout.SOUTH);
        body.add(sectionCard("DATE RANGES", controls));
        body.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel results = createBody();
        results.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel validation = new JLabel(" ");
        validation.setForeground(ORANGE);
        validation.setFont(new Font("Avenir Next", Font.PLAIN, 15));
        validation.setAlignmentX(Component.LEFT_ALIGNMENT);
        compareButton.addActionListener(event -> updateTrendComparison(results, validation));
        body.add(validation);
        body.add(results);
        updateTrendComparison(results, validation);

        return createPage("LISTENING TRENDS", "How mood patterns shift", body);
    }

    private JPanel createPage(String eyebrowText, String titleText, JPanel body) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BACKGROUND);

        JLabel eyebrow = new JLabel(eyebrowText);
        eyebrow.setForeground(ACCENT);
        eyebrow.setFont(new Font("Avenir Next", Font.BOLD, 13));
        JLabel title = new JLabel(titleText);
        title.setForeground(TEXT);
        title.setFont(new Font("Avenir Next", Font.BOLD, 32));
        JPanel heading = new JPanel(new BorderLayout(0, 7));
        heading.setOpaque(false);
        heading.add(eyebrow, BorderLayout.NORTH);
        heading.add(title, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        page.add(heading, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel createBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BACKGROUND);
        return body;
    }

    private void addLoadError(JPanel body) {
        if (loadError == null) {
            return;
        }
        String message = "Could not load the CSV data. Check data/songs.csv and "
                + "data/history.csv for the expected columns. Details: " + loadError;
        body.add(sectionCard("DATA LOAD ERROR", textPanel(message, "")));
        body.add(Box.createVerticalStrut(12));
    }

    private JPanel metricCard(String label, String value, String detail, Color accent) {
        RoundedPanel card = new RoundedPanel(SURFACE, 14);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 19, 17, 19));
        JLabel labelText = new JLabel(label);
        labelText.setForeground(MUTED);
        labelText.setFont(new Font("Avenir Next", Font.BOLD, 12));
        JLabel valueText = new JLabel(value);
        valueText.setForeground(TEXT);
        int valueFontSize = value.length() > 22 ? 16
            : value.length() > 15 ? 18 : 21;
        valueText.setFont(new Font("Avenir Next", Font.BOLD, valueFontSize));
        valueText.setToolTipText(value);
        JLabel detailText = new JLabel(detail);
        detailText.setForeground(accent);
        detailText.setFont(new Font("Avenir Next", Font.PLAIN, 14));
        JPanel lower = new JPanel(new BorderLayout(0, 3));
        lower.setOpaque(false);
        lower.add(valueText, BorderLayout.CENTER);
        lower.add(detailText, BorderLayout.SOUTH);
        card.add(labelText, BorderLayout.NORTH);
        card.add(lower, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(220, 122));
        return card;
    }

    private JPanel sectionCard(String title, JComponent content) {
        RoundedPanel card = new RoundedPanel(SURFACE, 14);
        card.setLayout(new BorderLayout(0, 17));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel heading = new JLabel(title);
        heading.setForeground(MUTED);
        heading.setFont(new Font("Avenir Next", Font.BOLD, 13));
        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JPanel emptyState(String message) {
        RoundedPanel empty = new RoundedPanel(SURFACE, 14);
        empty.setLayout(new BorderLayout());
        empty.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel label = new JLabel(message);
        label.setForeground(MUTED);
        label.setFont(new Font("Avenir Next", Font.PLAIN, 16));
        empty.add(label, BorderLayout.CENTER);
        empty.setPreferredSize(new Dimension(440, 108));
        return empty;
    }

    private JPanel moodLegend(Map<String, Integer> plays,
            Map<String, Double> percentages, String dominantMood) {
        JPanel legend = new JPanel();
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setOpaque(false);
        for (String mood : plays.keySet()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
            JPanel swatchHolder = new JPanel(new GridBagLayout());
            swatchHolder.setOpaque(false);
            JPanel swatch = new JPanel();
            swatch.setBackground(AnalyticsCharts.moodColor(mood));
            swatch.setPreferredSize(new Dimension(12, 12));
            swatchHolder.add(swatch);
            JLabel name = new JLabel(mood);
            name.setForeground(mood.equals(dominantMood) ? ACCENT : TEXT);
            name.setFont(new Font("Avenir Next",
                mood.equals(dominantMood) ? Font.BOLD : Font.PLAIN, 16));
            JLabel value = new JLabel(String.format("%d  /  %.1f%%",
                    plays.getOrDefault(mood, 0), percentages.getOrDefault(mood, 0.0)));
            value.setForeground(MUTED);
            value.setFont(new Font("Avenir Next", Font.PLAIN, 15));
            row.add(swatchHolder, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(value, BorderLayout.EAST);
            legend.add(row);
        }
        return legend;
    }

    private JPanel textPanel(String text, String emptyText) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = new JLabel("<html><div style='width:320px'>"
                + (text.isEmpty() ? emptyText : text) + "</div></html>");
        label.setForeground(TEXT);
        label.setFont(new Font("Avenir Next", Font.PLAIN, 17));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel rankedList(Map<String, Integer> ranking) {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        if (ranking.isEmpty()) {
            JLabel none = new JLabel("No plays yet.");
            none.setForeground(MUTED);
            list.add(none);
            return list;
        }
        int position = 1;
        for (Map.Entry<String, Integer> entry : ranking.entrySet()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
            JLabel rank = new JLabel(String.format("%02d", position++));
            rank.setForeground(ACCENT);
            rank.setFont(new Font("Avenir Next", Font.BOLD, 13));
            JLabel name = new JLabel(entry.getKey());
            name.setForeground(TEXT);
            name.setFont(new Font("Avenir Next", Font.PLAIN, 15));
            JLabel count = new JLabel(playLabel(entry.getValue()));
            count.setForeground(MUTED);
            count.setFont(new Font("Avenir Next", Font.PLAIN, 14));
            row.add(rank, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(count, BorderLayout.EAST);
            list.add(row);
        }
        return list;
    }

    private String playLabel(int plays) {
        return plays == 1 ? "1 play" : plays + " plays";
    }

    private String firstKey(Map<String, ?> values, String fallback) {
        return values.isEmpty() ? fallback : values.keySet().iterator().next();
    }

    private int firstValue(Map<String, Integer> values) {
        return values.isEmpty() ? 0 : values.values().iterator().next();
    }

    private LocalDate[] defaultPeriods() {
        if (history.isEmpty()) {
            LocalDate today = LocalDate.now();
            return new LocalDate[] {today, today, today, today};
        }
        LocalDate first = history.stream()
                .map(event -> event.getPlayedAt().toLocalDate())
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());
        LocalDate last = history.stream()
                .map(event -> event.getPlayedAt().toLocalDate())
                .max(LocalDate::compareTo)
                .orElse(first);
        if (first.equals(last)) {
            return new LocalDate[] {first, last, first, last};
        }
        long days = ChronoUnit.DAYS.between(first, last);
        LocalDate midpoint = first.plusDays(days / 2);
        return new LocalDate[] {first, midpoint, midpoint.plusDays(1), last};
    }

    private JSpinner datePicker(LocalDate date) {
        Date value = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(value, null, null,
                java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "MMM d, yyyy");
        editor.getTextField().setFont(new Font("Avenir Next", Font.PLAIN, 15));
        spinner.setEditor(editor);
        spinner.setPreferredSize(new Dimension(132, 40));
        return spinner;
    }

    private JPanel rangeControls(String title, JSpinner start, JSpinner end) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 8, 8);
        JLabel name = new JLabel(title);
        name.setForeground(ACCENT);
        name.setFont(new Font("Avenir Next", Font.BOLD, 13));
        panel.add(name, constraints);
        constraints.gridy = 1;
        JLabel from = new JLabel("FROM");
        from.setForeground(MUTED);
        from.setFont(new Font("Avenir Next", Font.BOLD, 12));
        panel.add(from, constraints);
        constraints.gridx = 1;
        panel.add(new JLabel("TO"), constraints);
        constraints.gridy = 2;
        JLabel toLabel = (JLabel) panel.getComponent(2);
        toLabel.setForeground(MUTED);
        toLabel.setFont(new Font("Avenir Next", Font.BOLD, 12));
        constraints.gridx = 0;
        panel.add(start, constraints);
        constraints.gridx = 1;
        panel.add(end, constraints);
        return panel;
    }

    private void updateTrendComparison(JPanel results, JLabel validation) {
        results.removeAll();
        validation.setText(" ");
        LocalDate startA = spinnerDate(firstStart);
        LocalDate endA = spinnerDate(firstEnd);
        LocalDate startB = spinnerDate(secondStart);
        LocalDate endB = spinnerDate(secondEnd);

        if (startA.isAfter(endA) || startB.isAfter(endB)) {
            validation.setText("Each start date must be on or before its end date.");
            results.revalidate();
            results.repaint();
            return;
        }

        List<ListeningEvent> periodA = PeriodAnalyzer.filterByPeriod(history, startA, endA);
        List<ListeningEvent> periodB = PeriodAnalyzer.filterByPeriod(history, startB, endB);
        JPanel counts = new JPanel(new GridLayout(1, 2, 12, 0));
        counts.setOpaque(false);
        counts.setAlignmentX(Component.LEFT_ALIGNMENT);
        counts.add(rangeSummary("PERIOD A", startA, endA, periodA.size(), ACCENT));
        counts.add(rangeSummary("PERIOD B", startB, endB, periodB.size(), ORANGE));
        results.add(counts);
        results.add(Box.createRigidArea(new Dimension(0, 12)));

        if (periodA.isEmpty() || periodB.isEmpty()) {
            results.add(emptyState("At least one period has no listening events. "
                    + "Choose ranges with data to compare genre and mood changes."));
        } else {
            Map<String, Double> genreChanges =
                    PeriodAnalyzer.calculateGenrePercentageChanges(periodA, periodB);
            Map<String, Double> moodChanges =
                    PeriodAnalyzer.calculateMoodPercentageChanges(periodA, periodB);

            results.add(sectionCard("MOOD SHARE CHANGE  /  PERCENTAGE POINTS",
                    moodChangePanel(moodChanges)));
            results.add(Box.createRigidArea(new Dimension(0, 12)));
            results.add(sectionCard("COMPARISON SUMMARY",
                    centeredTextPanel(moodChangeMessage(moodChanges))));
            results.add(Box.createRigidArea(new Dimension(0, 12)));
            results.add(sectionCard("GENRE SHARE CHANGE  /  SUPPORTING CONTEXT",
                    AnalyticsCharts.percentageChanges(genreChanges)));
        }

        results.revalidate();
        results.repaint();
    }

    private JPanel moodChangePanel(Map<String, Double> moodChanges) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel key = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        key.setOpaque(false);
        key.add(changeKey("Increase", ACCENT));
        key.add(changeKey("Decrease", new Color(164, 135, 231)));

        panel.add(key, BorderLayout.NORTH);
        panel.add(AnalyticsCharts.percentageChanges(moodChanges), BorderLayout.CENTER);
        return panel;
    }

    private JPanel changeKey(String label, Color color) {
        JPanel item = new JPanel(new BorderLayout(7, 0));
        item.setOpaque(false);

        JPanel swatch = new JPanel();
        swatch.setOpaque(true);
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(12, 12));

        JLabel text = new JLabel(label);
        text.setForeground(TEXT);
        text.setFont(new Font("Avenir Next", Font.BOLD, 14));

        item.add(swatch, BorderLayout.WEST);
        item.add(text, BorderLayout.CENTER);
        return item;
    }

    private String moodChangeMessage(Map<String, Double> moodChanges) {
        String biggestIncreaseMood = null;
        double biggestIncrease = 0;
        String biggestDecreaseMood = null;
        double biggestDecrease = 0;

        for (Map.Entry<String, Double> entry : moodChanges.entrySet()) {
            double change = entry.getValue();
            if (change > biggestIncrease) {
                biggestIncrease = change;
                biggestIncreaseMood = entry.getKey();
            }
            if (change < biggestDecrease) {
                biggestDecrease = change;
                biggestDecreaseMood = entry.getKey();
            }
        }

        if (biggestIncreaseMood == null && biggestDecreaseMood == null) {
            return "Mood shares showed no meaningful change between these periods.";
        }

        String increaseText = biggestIncreaseMood == null
                ? ""
                : String.format("%s increased by %.1f percentage points",
                        biggestIncreaseMood, biggestIncrease);
        String decreaseText = biggestDecreaseMood == null
                ? ""
                : String.format("%s decreased by %.1f percentage points",
                        biggestDecreaseMood, Math.abs(biggestDecrease));

        if (!increaseText.isEmpty() && !decreaseText.isEmpty()) {
            return "The clearest shift was " + increaseText + " while "
                    + decreaseText + ".";
        }
        if (!increaseText.isEmpty()) {
            return "The clearest shift was " + increaseText + ".";
        }
        return "The clearest shift was " + decreaseText + ".";
    }

    private String listenLabel(int count) {
        return count == 1 ? "1 listen" : count + " listens";
    }

    private JPanel rangeSummary(String label, LocalDate start, LocalDate end,
            int eventCount, Color accent) {
        String range = DATE_FORMAT.format(start) + " to " + DATE_FORMAT.format(end);
        return metricCard(label, listenLabel(eventCount), range, accent);
    }

    private LocalDate spinnerDate(JSpinner spinner) {
        Date value = (Date) spinner.getValue();
        return value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void showPage(String page) {
        pageLayout.show(pagePanel, page);
        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            boolean selected = entry.getKey().equals(page);
            JButton button = entry.getValue();
            button.setForeground(selected ? ACCENT : MUTED);
            button.setBackground(selected ? SURFACE : SIDEBAR);
        }
    }

    private static class RoundedPanel extends JPanel {

        private final Color fill;
        private final int radius;

        private RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D drawing = (Graphics2D) graphics.create();
            drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            drawing.setColor(fill);
            drawing.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            drawing.dispose();
        }
    }

    private JPanel centeredTextPanel(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JLabel label = new JLabel("<html><div style='text-align:center;width:520px'>"
                + text + "</div></html>");
        label.setForeground(TEXT);
        label.setFont(new Font("Avenir Next", Font.BOLD, 17));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(label);
        return panel;
    }
}