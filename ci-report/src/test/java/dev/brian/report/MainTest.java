package dev.brian.report;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
class MainTest {
    @Test void reportsAndHandlesMissingArguments() throws Exception {
        var out = new ByteArrayOutputStream(); var err = new ByteArrayOutputStream();
        var file = Files.createTempFile("ci-runs", ".csv");
        try {
            Files.writeString(file, "conclusion,duration_seconds\nsuccess,42\n");
            assertEquals(0, Main.run(new String[]{file.toString()}, new PrintStream(out), new PrintStream(err)));
            assertTrue(out.toString().contains("Success rate: 100.0%"));
            assertEquals(2, Main.run(new String[]{}, new PrintStream(out), new PrintStream(err)));
            assertTrue(err.toString().contains("Usage:"));
        } finally { Files.deleteIfExists(file); }
    }
}
