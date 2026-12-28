package dev.hisun.mcp;

import java.util.Map;

public final class DtcCatalog {

    private static final Map<String, String> CODES = Map.ofEntries(
        Map.entry("P0107", "MAP Sensor Circuit Low Voltage — Check wiring to ground, 5V reference, and sensor connector."),
        Map.entry("P0108", "MAP Sensor Circuit High Voltage — Check for open ground, vacuum leak, or failed MAP sensor."),
        Map.entry("P0112", "Intake Air Temp (IAT) Sensor Low — Short to ground in sensor or harness."),
        Map.entry("P0113", "Intake Air Temp (IAT) Sensor High — Open circuit or unplugged IAT sensor."),
        Map.entry("P0117", "Coolant Temp (CLT) Sensor Low — Short to ground; check sensor resistance and harness."),
        Map.entry("P0118", "Coolant Temp (CLT) Sensor High — Open circuit, unplugged sensor, or damaged wire."),
        Map.entry("P0122", "TPS Circuit Low Input — Verify 5V ref, throttle body connector, and TPS idle voltage (~0.45-0.65V)."),
        Map.entry("P0123", "TPS Circuit High Input — Check for shorted signal to 5V or open sensor ground."),
        Map.entry("P0131", "O2 Sensor Circuit Low (Lean) — Check exhaust leaks, fuel pressure, injector clog, or O2 ground."),
        Map.entry("P0132", "O2 Sensor Circuit High (Rich) — Check stuck injector, fouled plug, high fuel pressure, or O2 short."),
        Map.entry("P0201", "Injector 1 Circuit Malfunction — Inspect injector plug, coil resistance (~12-16 ohm), and ECU driver."),
        Map.entry("P0335", "Crankshaft Position (CKP) Sensor — Check air gap, flywheel debris, and CKP harness."),
        Map.entry("P0351", "Ignition Coil Primary/Secondary — Inspect coil connector, spark plug cap, and ground."),
        Map.entry("P0505", "Idle Air Control (IAC) System — Clean throttle body bypass passage and verify IAC stepper wiring."),
        Map.entry("P0562", "System Voltage Low — Load-test battery, check stator output and regulator/rectifier.")
    );

    private DtcCatalog() {}

    public static String describe(String rawCode) {
        String code = rawCode == null ? "" : rawCode.trim().toUpperCase();
        String desc = CODES.get(code);
        if (desc == null) {
            return "Unknown DTC: " + code + ". Verify against your HiSun/Delphi MT05 service manual.";
        }
        return code + ": " + desc;
    }
}
