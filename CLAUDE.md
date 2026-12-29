### `CLAUDE.md`

```markdown
# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

`hisun-mcp` is a **Model Context Protocol (MCP) server** built with **Java 25**, **Spring Boot 4.2.1**, and **Spring AI 2.1.1** (`spring-ai-starter-mcp-server`). It is a standalone stdio MCP server (`dev.hisun:hisun-mcp:0.0.1-SNAPSHOT`) that exposes HiSun Sector 250 EFI diagnostic tools to MCP clients (Claude Code, JetBrains Junie, etc.).

## Build & Run

- **Java 25** is required (verified with GraalVM CE `25.0.5.0.3` via SDKMAN, typically at `$HOME/.sdkman/candidates/java/current/bin/java`).
- **Maven 3.9+** is required (verified with Apache Maven `3.10.3`).
- The project is managed by **Maven** (`pom.xml` uses `spring-boot-starter-parent` and `spring-ai-bom`).

### Build the project

```bash
mvn -f "$HISUN_MCP_HOME/pom.xml" clean package

This builds the executable Spring Boot JAR:

```text
$HISUN_MCP_HOME/target/hisun-mcp-0.0.1-SNAPSHOT.jar
```

### Run tests

```bash
mvn -f "$HISUN_MCP_HOME/pom.xml" test
```

## Architecture

### Core Application

- **Entry point**: `src/main/java/dev/hisun/mcp/HiSunMcpApplication.java` — the `@SpringBootApplication` class that boots the MCP stdio server and registers the tool provider.
- **Tool definitions**: `src/main/java/dev/hisun/mcp/HiSunTools.java` — a `@Component` with `@Tool`-annotated methods published as MCP tools; input schemas are generated from method signatures.
- **Configuration**: `src/main/resources/application.properties` (stdio transport, no web server) and `src/main/resources/logback.xml` (logs to stderr).
- **Support code**: `DtcCatalog` and `FuelTrimAnalyzer` hold the diagnostic logic.

### Current MCP Tools

| Tool | Parameters | Purpose |
| :--- | :--- | :--- |
| `decode_dtc` | `code` (string, required) — DTC code, e.g. `P0122` | Decode a HiSun/Delphi EFI fault code with likely causes and checks. |
| `analyze_fuel_trim_cells` | `csvPath` (string, required); `thresholdPct` (number, optional, default `8.0`) | Bucket telemetry CSV into an RPM x TPS grid and flag lean/rich fuel trim drift. |

Sample Data
Reference data files for diagnostics live under $HISUN_MCP_HOME/sample-data/. Inspect these files to understand the expected telemetry schemas and diagnostic data formats before modifying analysis logic.

Key Guidelines
Java 25: Use Java 25 features. The Spring Boot parent handles compiler configuration.

MCP Stdio Transport: The server communicates via stdin/stdout. Never write anything to stdout other than MCP JSON-RPC messages. All logging must go to stderr (already configured via logback.xml).

Spring AI Tools: Add new tools by annotating methods with @Tool (org.springframework.ai.tool.annotation.Tool) in HiSunTools (or another component registered in the ToolCallbackProvider bean). Use @ToolParam for parameter descriptions.

Documentation: Keep README.md and CLAUDE.md up to date whenever tools, build configuration, or behavior changes.

Testing: Add JUnit tests under the test source tree mirroring the main package structure; run with mvn test.JUnit tests under `src/test/java` mirroring the main package structure; run with `mvn test`.