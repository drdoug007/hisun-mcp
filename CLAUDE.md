# CLAUDE.md

Guidance for Claude Code and other AI coding assistants working in `drdoug007/hisun-mcp`.

## Project Overview

- **Coordinates:** `dev.hisun:hisun-mcp:0.1.0-SNAPSHOT`
- **Purpose:** Model Context Protocol (MCP) server for **HiSun Sector 250 EFI fault code and fuel trim diagnostics**.
- **Main Class:** `dev.hisun.mcp.HiSunMcpServer`
- **Language / Runtime:** Java 25 (`maven.compiler.release` = `25`), verified on GraalVM CE `25.0.5.0.3` (macOS aarch64, SDKMAN at `$HOME/.sdkman/candidates/java/current/bin/java`).
- **Build Tool:** Apache Maven (`3.10.3`), packaging a runnable fat JAR with `maven-shade-plugin:3.6.0`.
- **Key Dependencies:**
  - `io.modelcontextprotocol.sdk:mcp:0.10.0` (Official MCP Java SDK)
  - `org.slf4j:slf4j-simple:2.0.17` (logs to `stderr` by default — safe for MCP stdio)

## Repository Layout

```text
hisun-mcp/
├── sample-data/        # HiSun Sector 250 reference/fixture data
├── src/main/           # Application source code (dev.hisun.mcp.HiSunMcpServer)
├── .gitignore
├── pom.xml             # Maven config & shade plugin
├── README.md
└── CLAUDE.md
```

## Build & Run Commands

```bash
# Compile, test, and build shaded fat JAR
mvn clean package

# Compile only
mvn compile

# Run tests only
mvn test

# Run the packaged shaded JAR (stdio transport)
$HOME/.sdkman/candidates/java/current/bin/java -jar $HISUN_MCP_HOME/target/hisun-mcp-0.1.0-SNAPSHOT.jar
```

Note: `maven-shade-plugin` produces benign warnings about overlapping `META-INF/LICENSE`, `META-INF/NOTICE`, `META-INF/MANIFEST.MF`, and `META-INF/versions/9/module-info.class` entries from transitive jars (Jackson, ByteBuddy, SLF4J, Reactor). Do not treat those warnings as build failures unless shading actually breaks runtime behavior.

## Coding & Architecture Guidelines

1. **MCP stdio Safety:** Never write logs, banners, or debug prints to `stdout`. Keep `slf4j-simple` routed to `stderr` so JSON-RPC framing is never corrupted.
2. **Java 25 Idioms:** Use modern Java 25 features (records, sealed interfaces, pattern matching, text blocks) where they improve clarity.
3. **Minimal Dependencies:** Stick to `io.modelcontextprotocol.sdk:mcp`, `slf4j-simple`, and standard JDK 25 APIs (plus transitive Jackson where needed) unless a new dependency is clearly justified.
4. **Domain Data Integrity:** Treat `sample-data/` as the source of truth for fixture data. Never invent HiSun Sector 250 EFI fault codes, fuel trim thresholds, or sensor specifications without verifying against `sample-data/` or official manuals.
5. **Shading Awareness:** `mainClass` is configured in `pom.xml` via `ManifestResourceTransformer` (`dev.hisun.mcp.HiSunMcpServer`). Update `pom.xml` if the entry point moves or is renamed.

## Verification Checklist

1. Run `mvn clean package` and confirm `BUILD SUCCESS` and creation of `target/hisun-mcp-0.1.0-SNAPSHOT.jar`.
2. Ensure no extraneous output is emitted to `stdout` on server startup.
3. Validate inputs on new MCP tools/resources and return clear structured errors on invalid arguments.
4. Keep `README.md` and `CLAUDE.md` in sync with any new tools, resources, or configuration changes.
