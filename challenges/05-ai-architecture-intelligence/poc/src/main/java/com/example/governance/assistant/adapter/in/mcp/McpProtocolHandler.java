package com.example.governance.assistant.adapter.in.mcp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * JSON-RPC handling for the MCP Streamable HTTP endpoint, free of any web framework so it can be tested directly.
 *
 * <p>Dual-era, so that both current and older assistants can connect:
 * <ul>
 *   <li><b>Modern (2026-07-28)</b>: stateless; every request carries its protocol version in {@code _meta} and in
 *   headers that must match the body; {@code server/discover} advertises the supported versions.</li>
 *   <li><b>Legacy (2025-03-26 to 2025-11-25)</b>: an {@code initialize} handshake, then plain requests. No session
 *   is kept, because every tool is stateless.</li>
 * </ul>
 * Tool failures come back as results with {@code isError: true}, so the assistant can read and correct them;
 * protocol failures come back as JSON-RPC errors.
 */
final class McpProtocolHandler {

    static final String MODERN_VERSION = "2026-07-28";
    static final List<String> LEGACY_VERSIONS = List.of("2025-11-25", "2025-06-18", "2025-03-26");
    static final String META_VERSION = "io.modelcontextprotocol/protocolVersion";

    static final int INVALID_REQUEST = -32600;
    static final int METHOD_NOT_FOUND = -32601;
    static final int INVALID_PARAMS = -32602;
    static final int HEADER_MISMATCH = -32020;
    static final int UNSUPPORTED_PROTOCOL_VERSION = -32022;

    private static final String INSTRUCTIONS = """
            Architecture governance tools for delivery teams. Use them to understand the rules, draft and pre-check \
            a solution manifest, and read gate evidence. A pre-check is advisory: only the Design gate run on a \
            manifest confirmed by a named reviewer is binding. These tools cannot confirm fields, finalise a \
            manifest, approve an exception, or run the binding gate; those decisions stay with people.""";

    private final Map<String, McpTool> tools = new LinkedHashMap<>();
    private final String serverName;
    private final String serverVersion;

    McpProtocolHandler(List<McpTool> tools, String serverName, String serverVersion) {
        tools.forEach(t -> this.tools.put(t.name(), t));
        this.serverName = serverName;
        this.serverVersion = serverVersion;
    }

    /** Convenience for tests: headers as a plain map with exact names. */
    McpResponse handle(Map<String, Object> body, Map<String, String> headers) {
        return handle(body, name -> Optional.ofNullable(headers.get(name)));
    }

    /**
     * @param body   the parsed JSON-RPC message
     * @param header case-insensitive lookup of an HTTP request header
     */
    McpResponse handle(Map<String, Object> body, Function<String, Optional<String>> header) {
        if (body == null || !"2.0".equals(body.get("jsonrpc")) || !(body.get("method") instanceof String method)) {
            return error(400, null, INVALID_REQUEST, "Expected a JSON-RPC 2.0 request or notification", null);
        }
        Object id = body.get("id");
        Map<String, Object> params = map(body.get("params"));
        if (!body.containsKey("id")) {
            return new McpResponse(202, null);
        }
        Object metaVersion = map(params.get("_meta")).get(META_VERSION);
        return metaVersion == null
                ? legacy(id, method, params, header)
                : modern(id, method, params, metaVersion.toString(), header);
    }

    private McpResponse modern(Object id, String method, Map<String, Object> params, String version,
                               Function<String, Optional<String>> header) {
        Optional<String> headerVersion = header.apply("MCP-Protocol-Version");
        if (headerVersion.isEmpty() || !headerVersion.get().equals(version)) {
            return error(400, id, HEADER_MISMATCH, "Header mismatch: MCP-Protocol-Version header '"
                    + headerVersion.orElse("(missing)") + "' does not match body value '" + version + "'", null);
        }
        if (!MODERN_VERSION.equals(version)) {
            List<String> supported = new ArrayList<>();
            supported.add(MODERN_VERSION);
            supported.addAll(LEGACY_VERSIONS);
            return error(400, id, UNSUPPORTED_PROTOCOL_VERSION, "Unsupported protocol version",
                    Map.of("supported", supported, "requested", version));
        }
        Optional<String> headerMethod = header.apply("Mcp-Method");
        if (headerMethod.isEmpty() || !headerMethod.get().equals(method)) {
            return error(400, id, HEADER_MISMATCH, "Header mismatch: Mcp-Method header '"
                    + headerMethod.orElse("(missing)") + "' does not match body value '" + method + "'", null);
        }
        if ("tools/call".equals(method)) {
            Object name = params.get("name");
            Optional<String> headerName = header.apply("Mcp-Name");
            if (headerName.isEmpty() || !headerName.get().equals(Objects.toString(name))) {
                return error(400, id, HEADER_MISMATCH, "Header mismatch: Mcp-Name header '"
                        + headerName.orElse("(missing)") + "' does not match body value '" + name + "'", null);
            }
        }
        return switch (method) {
            case "server/discover" -> success(id, complete(Map.of(
                    "supportedVersions", List.of(MODERN_VERSION),
                    "capabilities", Map.of("tools", Map.of()),
                    "instructions", INSTRUCTIONS,
                    "_meta", Map.of("io.modelcontextprotocol/serverInfo", serverInfo()))));
            case "tools/list" -> success(id, complete(Map.of("tools", definitions())));
            case "tools/call" -> callTool(id, params, true);
            case "ping" -> success(id, complete(Map.of()));
            default -> error(404, id, METHOD_NOT_FOUND, "Method not found: " + method, null);
        };
    }

    private McpResponse legacy(Object id, String method, Map<String, Object> params,
                               Function<String, Optional<String>> header) {
        Optional<String> headerVersion = header.apply("MCP-Protocol-Version");
        if (headerVersion.isPresent() && !LEGACY_VERSIONS.contains(headerVersion.get())) {
            return error(400, id, HEADER_MISMATCH, "MCP-Protocol-Version " + headerVersion.get()
                    + " requires " + META_VERSION + " in the request _meta", null);
        }
        return switch (method) {
            case "initialize" -> {
                Object requested = params.get("protocolVersion");
                String chosen = LEGACY_VERSIONS.contains(Objects.toString(requested))
                        ? requested.toString() : LEGACY_VERSIONS.get(0);
                yield success(id, Map.of(
                        "protocolVersion", chosen,
                        "capabilities", Map.of("tools", Map.of("listChanged", false)),
                        "serverInfo", serverInfo(),
                        "instructions", INSTRUCTIONS));
            }
            case "tools/list" -> success(id, Map.of("tools", definitions()));
            case "tools/call" -> callTool(id, params, false);
            case "ping" -> success(id, Map.of());
            default -> error(200, id, METHOD_NOT_FOUND, "Method not found: " + method, null);
        };
    }

    private McpResponse callTool(Object id, Map<String, Object> params, boolean modern) {
        McpTool tool = tools.get(Objects.toString(params.get("name")));
        if (tool == null) {
            return error(200, id, INVALID_PARAMS, "Unknown tool: " + params.get("name"), null);
        }
        McpTool.Result result;
        try {
            result = tool.handler().apply(map(params.get("arguments")));
        } catch (RuntimeException e) {
            result = McpTool.Result.error(tool.name() + " failed: " + e.getMessage());
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("content", List.of(Map.of("type", "text", "text", result.text())));
        body.put("isError", result.error());
        return success(id, modern ? complete(body) : body);
    }

    private List<Map<String, Object>> definitions() {
        return tools.values().stream().map(McpTool::definition).toList();
    }

    private Map<String, Object> serverInfo() {
        return Map.of("name", serverName, "version", serverVersion);
    }

    private static Map<String, Object> complete(Map<String, Object> result) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("resultType", "complete");
        r.putAll(result);
        return r;
    }

    private static McpResponse success(Object id, Map<String, Object> result) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("id", id);
        body.put("result", result);
        return new McpResponse(200, body);
    }

    private static McpResponse error(int status, Object id, int code, String message, Map<String, Object> data) {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("code", code);
        err.put("message", message);
        if (data != null) {
            err.put("data", data);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        if (id != null) {
            body.put("id", id);
        }
        body.put("error", err);
        return new McpResponse(status, body);
    }

    /**
     * DNS-rebinding protection required by the Streamable HTTP transport: a browser page on another origin must not
     * reach this local server. Requests without an Origin header (assistants, command-line clients) are allowed.
     */
    static boolean isAllowedOrigin(String origin) {
        if (origin == null || origin.isBlank()) {
            return true;
        }
        try {
            String host = java.net.URI.create(origin.trim()).getHost();
            return host != null && (host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]"));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static McpResponse forbiddenOrigin(String origin) {
        return error(403, null, INVALID_REQUEST, "Origin not allowed: " + origin, null);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object value) {
        return value instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }
}
