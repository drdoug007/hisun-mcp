package dev.hisun.mcp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class FuelTrimAnalyzer {

    private record CellKey(int rpmBucket, String tpsBucket) {}

    private FuelTrimAnalyzer() {}

    public static String analyzeCsv(String csvPath, double thresholdPct) {
        Path path = Path.of(csvPath);
        if (!Files.exists(path)) {
            return "CSV file not found: " + csvPath;
        }

        List<TelemetrySample> samples = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(path);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                String[] cols = line.split(",");
                if (cols.length < 8) continue;
                samples.add(new TelemetrySample(
                    Long.parseLong(cols[0].trim()),
                    Integer.parseInt(cols[1].trim()),
                    Double.parseDouble(cols[2].trim()),
                    Double.parseDouble(cols[3].trim()),
                    Double.parseDouble(cols[4].trim()),
                    Double.parseDouble(cols[5].trim()),
                    Double.parseDouble(cols[6].trim()),
                    Double.parseDouble(cols[7].trim())
                ));
            }
        } catch (IOException | NumberFormatException e) {
            return "Failed to parse CSV: " + e.getMessage();
        }

        if (samples.isEmpty()) {
            return "No valid telemetry rows found in: " + csvPath;
        }

        Map<CellKey, List<TelemetrySample>> grid = new TreeMap<>(
            Comparator.comparingInt(CellKey::rpmBucket).thenComparing(CellKey::tpsBucket)
        );
        for (TelemetrySample s : samples) {
            CellKey key = new CellKey(rpmBucket(s.rpm()), tpsBucket(s.tpsPct()));
            grid.computeIfAbsent(key, _ -> new ArrayList<>()).add(s);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Analyzed ").append(samples.size())
          .append(" samples (flag threshold: +/-").append(thresholdPct).append("%)\n\n");

        int flagged = 0;
        for (var entry : grid.entrySet()) {
            List<TelemetrySample> cell = entry.getValue();
            DoubleSummaryStatistics trimStats = cell.stream()
                .mapToDouble(TelemetrySample::totalTrimPct).summaryStatistics();
            DoubleSummaryStatistics o2Stats = cell.stream()
                .mapToDouble(TelemetrySample::o2Volts).summaryStatistics();

            double meanTrim = trimStats.getAverage();
            String flag = "";
            if (cell.size() >= 3 && meanTrim >= thresholdPct) {
                flag = " [LEAN_DRIFT]";
                flagged++;
            } else if (cell.size() >= 3 && meanTrim <= -thresholdPct) {
                flag = " [RICH_DRIFT]";
                flagged++;
            }

            sb.append(String.format(
                "RPM %4d | TPS %-8s | n=%3d | meanTrim=%+6.2f%% | O2=%.2f-%.2fV%s%n",
                entry.getKey().rpmBucket(),
                entry.getKey().tpsBucket(),
                cell.size(),
                meanTrim,
                o2Stats.getMin(),
                o2Stats.getMax(),
                flag
            ));
        }

        sb.append("\nFlagged cells: ").append(flagged);
        return sb.toString();
    }

    private static int rpmBucket(int rpm) {
        return (rpm / 1000) * 1000;
    }

    private static String tpsBucket(double tpsPct) {
        if (tpsPct < 10) return "0-10%";
        if (tpsPct < 25) return "10-25%";
        if (tpsPct < 50) return "25-50%";
        if (tpsPct < 75) return "50-75%";
        return "75-100%";
    }
}
