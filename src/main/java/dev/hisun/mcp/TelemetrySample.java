package dev.hisun.mcp;

public record TelemetrySample(
    long timestampMs,
    int rpm,
    double tpsPct,
    double o2Volts,
    double stftPct,
    double ltftPct,
    double coolantTempC,
    double batteryVolts
) {
    public double totalTrimPct() {
        return stftPct + ltftPct;
    }
}
