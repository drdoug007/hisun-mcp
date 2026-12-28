package dev.hisun.mcp;

import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;

import java.util.List;

public class HiSunMcpServer {

    public static void main(String[] args) {
        var transport = new StdioServerTransportProvider();

        McpSyncServer server = McpServer.sync(transport)
            .serverInfo("hisun-diagnostics-mcp", "0.1.0")
            .capabilities(McpSchema.ServerCapabilities.builder()
                .tools(true)
                .build())
            .tool(
                new McpSchema.Tool(
                    "decode_dtc",
                    "Decode a HiSun/Delphi EFI diagnostic trouble code and list likely causes and checks.",
                    """
                    {
                      "type": "object",
                      "properties": {
                        "code": { "type": "string", "description": "DTC code, e.g. P0122 or P0131" }
                      },
                      "required": ["code"]
                    }
                    """
                ),
                (exchange, arguments) -> {
                    String code = String.valueOf(arguments.get("code"));
                    String result = DtcCatalog.describe(code);
                    return new McpSchema.CallToolResult(
                        List.of(new McpSchema.TextContent(result)),
                        false
                    );
                }
            )
            .tool(
                new McpSchema.Tool(
                    "analyze_fuel_trim_cells",
                    "Bucket a telemetry CSV into an RPM x TPS grid and flag cells with lean/rich fuel trim drift.",
                    """
                    {
                      "type": "object",
                      "properties": {
                        "csv_path": { "type": "string", "description": "Path to recorded telemetry CSV" },
                        "threshold_pct": { "type": "number", "description": "Trim drift flag threshold (default 8.0)" }
                      },
                      "required": ["csv_path"]
                    }
                    """
                ),
                (exchange, arguments) -> {
                    String csvPath = String.valueOf(arguments.get("csv_path"));
                    double threshold = arguments.get("threshold_pct") instanceof Number n
                        ? n.doubleValue() : 8.0;
                    String report = FuelTrimAnalyzer.analyzeCsv(csvPath, threshold);
                    return new McpSchema.CallToolResult(
                        List.of(new McpSchema.TextContent(report)),
                        false
                    );
                }
            )
            .build();

        Runtime.getRuntime().addShutdownHook(new Thread(server::closeGracefully));
    }
}
