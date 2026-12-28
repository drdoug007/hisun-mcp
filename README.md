# hisun-mcp

A Model Context Protocol (MCP) server for **HiSun Sector 250 EFI fault code and fuel trim diagnostics**, built with **Java 25** and the official **MCP Java SDK**.

---

## Overview

`hisun-mcp` (`dev.hisun:hisun-mcp:0.1.0-SNAPSHOT`) packages as a single runnable fat JAR via the Maven Shade Plugin (`dev.hisun.mcp.HiSunMcpServer`) and communicates over **stdio** for seamless integration with MCP-compatible clients such as Claude Code and JetBrains Junie.

### Key Dependencies

| Dependency | Version | Purpose |
| :--- | :--- | :--- |
| `io.modelcontextprotocol.sdk:mcp` | `0.10.0` | Official Model Context Protocol Java SDK |
| `org.slf4j:slf4j-simple` | `2.0.17` | Lightweight logging to `stderr` (safe for MCP stdio framing) |
| `com.fasterxml.jackson.core:jackson-*` | `2.17.0` | JSON serialization (transitive via MCP SDK) |
| `io.projectreactor:reactor-core` | `3.7.0` | Reactive transport support (transitive via MCP SDK) |

### Repository Structure

```text
hisun-mcp/
├── sample-data/        # Seed / reference data files for diagnostics
├── src/
│   └── main/           # Java 25 source code (entry point: dev.hisun.mcp.HiSunMcpServer)
├── .gitignore
├── pom.xml             # Maven build & shade configuration
├── README.md
└── CLAUDE.md
```

---

## Prerequisites

- **Java 25** (verified with GraalVM CE `25.0.5.0.3` via SDKMAN)
- **Maven 3.9+** (verified with Apache Maven `3.10.3`)

Verify your environment:

```bash
java -version
mvn -version
```

---

## Building

Compile and package the runnable shaded fat JAR:

```bash
mvn clean package
```

This builds:

```text
target/hisun-mcp-0.1.0-SNAPSHOT.jar
```

*(Note: Maven Shade Plugin emits standard warnings about overlapping `META-INF/LICENSE`, `META-INF/NOTICE`, `META-INF/MANIFEST.MF`, and `META-INF/versions/9/module-info.class` entries across transitive dependencies. These are harmless for execution.)*

---

## Running with an MCP Client

Because `slf4j-simple` logs to `stderr` by default, `stdout` remains clean for JSON-RPC MCP stdio communication.

On macOS with SDKMAN, prefer using the full path to `java` so GUI-launched MCP clients do not miss your shell `PATH`.

### Claude Code

```bash
claude mcp add hisun-mcp -- $HOME/.sdkman/candidates/java/current/bin/java -jar $HISUN_MCP_HOME/target/hisun-mcp-0.1.0-SNAPSHOT.jar
```

### Generic MCP JSON Config (`mcpServers`)

```json
{
  "mcpServers": {
    "hisun-mcp": {
      "command": "$HOME/.sdkman/candidates/java/current/bin/java",
      "args": [
        "-jar",
        "$HISUN_MCP_HOME/target/hisun-mcp-0.1.0-SNAPSHOT.jar"
      ]
    }
  }
}
```

*(Replace the `java` binary path and JAR path if running on a different machine.)*

---

## Sample Data

Reference data files for HiSun Sector 250 EFI diagnostics live under `sample-data/`. Inspect those files to verify schemas, fault codes, and fuel trim units before modifying parsers or adding tools.

---

## Development

- Target **Java 25** (`maven.compiler.release` = `25`).
- Keep `stdout` strictly reserved for MCP JSON-RPC messages; send all logs and diagnostics to `stderr`.
- Update `README.md` and `CLAUDE.md` whenever tools, resources, or build settings change.

---

## License

No license is currently specified in this repository. Add a `LICENSE` file if you plan to distribute or accept external contributions.
