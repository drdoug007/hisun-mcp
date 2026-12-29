package dev.hisun.mcp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HiSunToolsTest {

    private final HiSunTools tools = new HiSunTools();

    @Test
    void decodeKnownDtcReturnsDescription() {
        String result = tools.decodeDtc("P0122");
        assertTrue(result.startsWith("P0122: "), result);
    }

    @Test
    void decodeDtcIsCaseInsensitiveAndTrims() {
        String result = tools.decodeDtc(" p0131 ");
        assertTrue(result.startsWith("P0131: "), result);
    }

    @Test
    void decodeUnknownDtcReportsUnknown() {
        String result = tools.decodeDtc("P9999");
        assertTrue(result.startsWith("Unknown DTC: P9999"), result);
    }

    @Test
    void analyzeMissingCsvReportsNotFound() {
        String result = tools.analyzeFuelTrimCells("/no/such/file.csv", null);
        assertTrue(result.startsWith("CSV file not found:"), result);
    }

    @Test
    void analyzeSampleCsvProducesReport() {
        String result = tools.analyzeFuelTrimCells("sample-data/telemetry.csv", null);
        assertTrue(result.contains("RPM") || result.contains("rpm"), result);
    }
}