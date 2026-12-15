package dev.brian.report;

import dev.brian.ci.CiMetrics;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class Main {
    private Main() {}
    public static void main(String[] args) { System.exit(run(args, System.out, System.err)); }
    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length != 1) { err.println("Usage: java -jar ci-report.jar <runs.csv>"); return 2; }
        try (var reader = Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8)) {
            var s = CiMetrics.read(reader);
            out.println("CI workflow report");
            out.printf("Runs: %d | Success: %d | Failed: %d | Other: %d%n", s.runs(), s.successes(), s.failures(), s.other());
            out.println(Double.isNaN(s.successRate()) ? "Success rate: N/A (no classified runs)" : String.format(Locale.ROOT, "Success rate: %.1f%% (success / (success + failed))", s.successRate()));
            out.printf("Duration (seconds): p50=%d | p95=%d%n", s.medianSeconds(), s.p95Seconds());
            return 0;
        } catch (IOException | IllegalArgumentException e) {
            err.println("Could not create report: " + e.getMessage()); return 1;
        }
    }
}
