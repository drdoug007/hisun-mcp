package dev.hisun.mcp;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class HiSunTools {

    private static final double DEFAULT_TRIM_THRESHOLD_PCT = 8.0;

    @Tool(name = "decode_dtc",
          description = "Decode a HiSun/Delphi EFI diagnostic trouble code and list likely causes and checks.")
    public String decodeDtc(
            @ToolParam(description = "DTC code, e.g. P0122 or P0131") String code) {
        return DtcCatalog.describe(code);
    }

    @Tool(name = "analyze_fuel_trim_cells",
          description = "Bucket a telemetry CSV into an RPM x TPS grid and flag cells with lean/rich fuel trim drift.")
    public String analyzeFuelTrimCells(
            @ToolParam(description = "Path to recorded telemetry CSV") String csvPath,
            @ToolParam(required = false, description = "Trim drift flag threshold (default 8.0)") Double thresholdPct) {
        double threshold = thresholdPct != null ? thresholdPct : DEFAULT_TRIM_THRESHOLD_PCT;
        return FuelTrimAnalyzer.analyzeCsv(csvPath, threshold);
    }
}