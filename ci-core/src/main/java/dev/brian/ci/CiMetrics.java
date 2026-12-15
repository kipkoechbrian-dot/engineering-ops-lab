package dev.brian.ci;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Computes descriptive CI run metrics from a deliberately narrow CSV schema. */
public final class CiMetrics {
    private CiMetrics() {}
    public static final class Summary {
        private final int runs, successes, failures, other;
        private final double successRate;
        private final long medianSeconds, p95Seconds;
        Summary(int runs, int successes, int failures, int other, double successRate, long medianSeconds, long p95Seconds) {
            this.runs = runs; this.successes = successes; this.failures = failures; this.other = other;
            this.successRate = successRate; this.medianSeconds = medianSeconds; this.p95Seconds = p95Seconds;
        }
        public int runs() { return runs; }
        public int successes() { return successes; }
        public int failures() { return failures; }
        public int other() { return other; }
        public double successRate() { return successRate; }
        public long medianSeconds() { return medianSeconds; }
        public long p95Seconds() { return p95Seconds; }
    }

    /** CSV schema: conclusion,duration_seconds. Blank lines are ignored; malformed rows fail fast. */
    public static Summary read(Reader input) throws IOException {
        BufferedReader reader = new BufferedReader(input);
        String header = reader.readLine();
        if (header == null || !header.strip().equals("conclusion,duration_seconds")) {
            throw new IllegalArgumentException("Expected header: conclusion,duration_seconds");
        }
        List<Long> durations = new ArrayList<>();
        int success = 0, failure = 0, other = 0, lineNumber = 1;
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) continue;
            String[] fields = line.split(",", -1);
            if (fields.length != 2 || fields[0].isBlank()) throw invalid(lineNumber);
            String conclusion = fields[0].trim().toLowerCase(Locale.ROOT);
            long duration;
            try { duration = Long.parseLong(fields[1].trim()); }
            catch (NumberFormatException e) { throw invalid(lineNumber); }
            if (duration < 0) throw invalid(lineNumber);
            if (conclusion.equals("success")) success++;
            else if (conclusion.equals("failure") || conclusion.equals("timed_out") || conclusion.equals("startup_failure")) failure++;
            else other++;
            durations.add(duration);
        }
        if (durations.isEmpty()) throw new IllegalArgumentException("No runs found");
        durations.sort(Comparator.naturalOrder());
        int classified = success + failure;
        double rate = classified == 0 ? Double.NaN : 100.0 * success / classified;
        return new Summary(durations.size(), success, failure, other, rate,
                percentile(durations, 0.50), percentile(durations, 0.95));
    }

    private static long percentile(List<Long> sorted, double p) {
        return sorted.get((int) Math.ceil(p * sorted.size()) - 1); // nearest-rank definition
    }
    private static IllegalArgumentException invalid(int line) {
        return new IllegalArgumentException("Invalid CSV row at line " + line);
    }
}
