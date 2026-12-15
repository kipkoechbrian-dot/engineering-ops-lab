package dev.brian.ci;

import static org.junit.jupiter.api.Assertions.*;
import java.io.StringReader;
import org.junit.jupiter.api.Test;

class CiMetricsTest {
    @Test void calculatesCountsRateAndNearestRankPercentiles() throws Exception {
        var s = CiMetrics.read(new StringReader("conclusion,duration_seconds\nsuccess,60\nfailure,120\ncancelled,180\nsuccess,90\n"));
        assertEquals(4, s.runs()); assertEquals(2, s.successes()); assertEquals(1, s.failures()); assertEquals(1, s.other());
        assertEquals(66.6667, s.successRate(), 0.001); assertEquals(90, s.medianSeconds()); assertEquals(180, s.p95Seconds());
    }
    @Test void treatsTimeoutAsFailureAndIgnoresBlankLines() throws Exception {
        var s = CiMetrics.read(new StringReader("conclusion,duration_seconds\n\ntimed_out,30\nsuccess,10\n"));
        assertEquals(1, s.failures()); assertEquals(50.0, s.successRate()); assertEquals(10, s.medianSeconds());
    }
    @Test void returnsNaNForOnlyOtherOutcomes() throws Exception {
        assertTrue(Double.isNaN(CiMetrics.read(new StringReader("conclusion,duration_seconds\ncancelled,2\n")).successRate()));
    }
    @Test void rejectsMalformedInput() {
        for (String csv : new String[]{"bad\nsuccess,2", "conclusion,duration_seconds\n", "conclusion,duration_seconds\nsuccess,-1", "conclusion,duration_seconds\nsuccess,nope", "conclusion,duration_seconds\n,2", "conclusion,duration_seconds\nx,1,2"})
            assertThrows(IllegalArgumentException.class, () -> CiMetrics.read(new StringReader(csv)));
    }
}
