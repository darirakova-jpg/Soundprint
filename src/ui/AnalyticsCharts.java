package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

public final class AnalyticsCharts {

    private static final Color TEXT = new Color(239, 241, 235);
    private static final Color MUTED = new Color(151, 158, 151);
    private static final Color TRACK = new Color(53, 58, 57);
    private static final Color[] PALETTE = {
        new Color(199, 243, 107),
        new Color(164, 135, 231),
        new Color(239, 164, 91),
        new Color(109, 157, 191),
        new Color(111, 187, 153)
    };

    private AnalyticsCharts() {
    }

    public static JComponent genreBars(Map<String, Double> values) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(values.entrySet());
        entries.sort(Map.Entry.<String, Double>comparingByValue().reversed());

        JComponent chart = new ChartCanvas() {
            @Override
            protected void paintChart(Graphics2D graphics) {
                double maximum = entries.stream()
                        .mapToDouble(Map.Entry::getValue)
                        .max()
                        .orElse(0.0);
                int labelWidth = Math.min(148, Math.max(108, getWidth() / 3));
                int valueWidth = 84;
                int barX = labelWidth;
                int barWidth = Math.max(14, getWidth() - labelWidth - valueWidth - 16);
                int rowHeight = 34;

                for (int index = 0; index < entries.size(); index++) {
                    Map.Entry<String, Double> entry = entries.get(index);
                    int y = 12 + index * rowHeight;
                    graphics.setFont(new Font("Avenir Next", Font.PLAIN, 15));
                    graphics.setColor(TEXT);
                    graphics.drawString(entry.getKey(), 0, y + 14);

                    graphics.setColor(TRACK);
                    graphics.fillRoundRect(barX, y + 3, barWidth, 10, 10, 10);
                    int fillWidth = maximum == 0 ? 0
                            : (int) Math.round(barWidth * entry.getValue() / maximum);
                    graphics.setColor(PALETTE[index % PALETTE.length]);
                    graphics.fillRoundRect(barX, y + 3, fillWidth, 10, 10, 10);

                    graphics.setColor(MUTED);
                    graphics.drawString(String.format("%.2f plays", entry.getValue()),
                            barX + barWidth + 8, y + 13);
                }
            }
        };
        chart.setPreferredSize(new Dimension(340, Math.max(42, entries.size() * 38 + 16)));
        return chart;
    }

    public static JComponent moodDonut(Map<String, Double> percentages, int totalPlays) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(percentages.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));

        return new ChartCanvas() {
            @Override
            protected void paintChart(Graphics2D graphics) {
                int diameter = Math.min(210, Math.min(getWidth(), getHeight()) - 24);
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;
                int startAngle = 90;

                for (Map.Entry<String, Double> entry : entries) {
                    double percentage = entry.getValue();
                    if (percentage <= 0) {
                        continue;
                    }
                    int extent = (int) Math.round(percentage * 3.6);
                    graphics.setColor(moodColor(entry.getKey()));
                    graphics.fill(new Arc2D.Double(x, y, diameter, diameter,
                            startAngle, -extent, Arc2D.PIE));
                    startAngle -= extent;
                }

                int hole = (int) (diameter * 0.62);
                int inset = (diameter - hole) / 2;
                graphics.setColor(new Color(31, 34, 35));
                graphics.fillOval(x + inset, y + inset, hole, hole);

                graphics.setColor(TEXT);
                graphics.setFont(new Font("Avenir Next", Font.BOLD, 31));
                String count = Integer.toString(totalPlays);
                int textWidth = graphics.getFontMetrics().stringWidth(count);
                graphics.drawString(count, getWidth() / 2 - textWidth / 2,
                        getHeight() / 2 + 2);
                graphics.setColor(MUTED);
                graphics.setFont(new Font("Avenir Next", Font.PLAIN, 13));
                String label = "LISTENS";
                int labelWidth = graphics.getFontMetrics().stringWidth(label);
                graphics.drawString(label, getWidth() / 2 - labelWidth / 2,
                        getHeight() / 2 + 23);
            }
        };
    }

    public static JComponent percentageChanges(Map<String, Double> changes) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(changes.entrySet());
        entries.sort((first, second) -> Double.compare(
                Math.abs(second.getValue()), Math.abs(first.getValue())));

        JComponent chart = new ChartCanvas() {
            @Override
            protected void paintChart(Graphics2D graphics) {
                int labelWidth = 128;
                int valueWidth = 84;
                int halfWidth = Math.max(0,
                    (getWidth() - labelWidth - valueWidth - 16) / 2);
                int axisX = labelWidth + halfWidth;
                double maximum = entries.stream()
                        .mapToDouble(entry -> Math.abs(entry.getValue()))
                        .max()
                        .orElse(0.0);
                int rowHeight = 36;

                graphics.setColor(TRACK);
                graphics.fillRect(axisX, 5, 1, entries.size() * rowHeight + 8);

                for (int index = 0; index < entries.size(); index++) {
                    Map.Entry<String, Double> entry = entries.get(index);
                    double change = entry.getValue();
                    int y = 12 + index * rowHeight;
                    graphics.setFont(new Font("Avenir Next", Font.PLAIN, 14));
                    graphics.setColor(TEXT);
                    graphics.drawString(entry.getKey(), 0, y + 10);

                    int width = maximum == 0 ? 0
                            : (int) Math.round(halfWidth * Math.abs(change) / maximum);
                    graphics.setColor(change >= 0 ? PALETTE[0] : PALETTE[1]);
                        graphics.fillRoundRect(change >= 0 ? axisX : axisX - width,
                            y, width, 12, 10, 10);

                    graphics.setColor(MUTED);
                    graphics.drawString(String.format("%+.1f pp", change),
                            axisX + halfWidth + 8, y + 12);
                }
            }
        };
        chart.setPreferredSize(new Dimension(320, Math.max(42, entries.size() * 36 + 16)));
        return chart;
    }

    public static Color moodColor(String mood) {
        switch (mood) {
            case "Melancholic":
                return PALETTE[1];
            case "Energetic":
                return PALETTE[2];
            case "Calm":
                return PALETTE[3];
            case "Uplifting":
                return PALETTE[0];
            case "Unclassified":
                return new Color(113, 120, 116);
            default:
                return PALETTE[4];
        }
    }

    private abstract static class ChartCanvas extends JComponent {

        private ChartCanvas() {
            setOpaque(false);
        }

        @Override
        protected final void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D drawing = (Graphics2D) graphics.create();
            drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            drawing.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintChart(drawing);
            drawing.dispose();
        }

        protected abstract void paintChart(Graphics2D graphics);
    }
}