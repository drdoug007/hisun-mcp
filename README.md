hisun-mcp

A Model Context Protocol (MCP) server for **HiSun Sector 250 EFI fault code and fuel trim diagnostics**, built with **Java 25**, **Spring Boot 4.2.1**, and **Spring AI 2.1.1** (`spring-ai-starter-mcp-server`).

---

## Overview

`hisun-mcp` (`dev.hisun:hisun-mcp:0.0.1-SNAPSHOT`) is a Spring Boot application that exposes its diagnostic tools as MCP tools over **stdio** for seamless integration with MCP-compatible clients such as Claude Code and JetBrains Junie.

### Key Dependencies

| Dependency | Version | Purpose |
| :--- | :--- | :--- |
| `org.springframework.boot:spring-boot-starter-parent` | `4.2.1` | Spring Boot parent (dependency & plugin management) |
| `org.springframework.ai:spring-ai-starter-mcp-server` | `2.1.1` (via `spring-ai-bom`) | Spring AI MCP server auto-configuration (stdio transport) |
| `org.springframework.boot:spring-boot-starter-test` | `4.2.1` | Test support (JUnit 5, AssertJ, Mockito) |

### Repository Structure

```text
hisun-mcp/
├── sample-data/        # Seed / reference data files for diagnostics
├── src/
│   ├── main/
│   │   ├── java/dev/hisun/mcp/   # Java 25 source code
│   │   └── resources/            # application.properties, logback.xml
│   └── test/                     # Unit tests
├── .gitignore
├── pom.xml             # Maven build (Spring Boot parent + spring-boot-maven-plugin)
├── README.md
└── CLAUDE.md
```

### How it works

- `HiSunMcpApplication` is the `@SpringBootApplication` entry point. It registers a `ToolCallbackProvider` built from `HiSunTools`.
- `HiSunTools` is a `@Component` whose `@Tool`-annotated methods (`decode_dtc`, `analyze_fuel_trim_cells`) are published as MCP tools; input schemas are generated automatically from the method signatures.
- The MCP server runs on **stdio** (`spring.ai.mcp.server.stdio=true`, `spring.main.web-application-type=none`).
- Logging is routed to **stderr** via `logback.xml`, keeping `stdout` strictly for JSON-RPC framing.

---

## Prerequisites

- **Java 25** (verified with GraalVM CE `25.0.5.0.3` via SDKMAN)
- **Maven 3.9+** (verified with Apache Maven `3.10.3`)

Verify your environment:

```bash
java -version
mvn -version

Verify your environment:

```bash
java -version
mvn -version
```

---

## Building
Set HISUN_MCP_HOME to your checkout directory, then compile, run tests, and package the runnable Spring Boot JAR:

```bash
export HISUN_MCP_HOME=/path/to/hisun-mcp
cd "$HISUN_MCP_HOME"
mvn clean package
```

This builds:

```text
$HISUN_MCP_HOME/target/hisun-mcp-0.0.1-SNAPSHOT.jar
```

---

## Running with an MCP Client

Because logging is routed to `stderr`, `stdout` remains clean for JSON-RPC MCP stdio communication.

On macOS with SDKMAN, prefer using the full path to `java` so GUI-launched MCP clients do not miss your shell `PATH`.

### Claude Code

```bash
export HISUN_MCP_HOME=/path/to/hisun-mcp
claude mcp add hisun-mcp -- "$HOME/.sdkman/candidates/java/current/bin/java" -jar "$HISUN_MCP_HOME/target/hisun-mcp-0.0.1-SNAPSHOT.jar"
```

### Generic MCP JSON Config (`mcpServers`)

```json
{
  "mcpServers": {
    "hisun-mcp": {
      "command": "$HOME/.sdkman/candidates/java/current/bin/java",
      "args": [
        "-jar",
        "$HISUN_MCP_HOME/target/hisun-mcp-0.0.1-SNAPSHOT.jar"
      ]
    }
  }
}
```
(Note: Some GUI-launched MCP clients do not expand $HOME or $HISUN_MCP_HOME inside mcp.json; substitute literal paths if your client requires them.)

*(Replace the `java` binary path and JAR path if running on a different machine.)*

---

## Tools

| Tool | Parameters | Description |
| :--- | :--- | :--- |
| `decode_dtc` | `code` (string, required) — DTC code, e.g. `P0122` | Decode a HiSun/Delphi EFI diagnostic trouble code and list likely causes and checks. |
| `analyze_fuel_trim_cells` | `csvPath` (string, required) — path to telemetry CSV; `thresholdPct` (number, optional, default `8.0`) | Bucket a telemetry CSV into an RPM x TPS grid and flag cells with lean/rich fuel trim drift. |

---

## Sample Data
Reference data files for HiSun Sector 250 EFI diagnostics live under $HISUN_MCP_HOME/sample-data/. Inspect those files to verify schemas, fault codes, and fuel trim units before modifying parsers or adding tools.

---

## Development

- Target **Java 25** (`<java.version>25</java.version>` managed by the Spring Boot parent).
- Keep `stdout` strictly reserved for MCP JSON-RPC messages; all logs go to `stderr` (see `src/main/resources/logback.xml`).
- Add new MCP tools by annotating methods in `HiSunTools` (or another `@Component` registered via `MethodToolCallbackProvider`) with `@Tool`.
- Update `README.md` and `CLAUDE.md` whenever tools, resources, or build settings change.

---

## License
MIT