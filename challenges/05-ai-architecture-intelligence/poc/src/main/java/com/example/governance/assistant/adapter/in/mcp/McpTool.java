package com.example.governance.assistant.adapter.in.mcp;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * One tool offered to AI assistants over MCP.
 *
 * @param readOnly the tool reads and computes only; it never confirms, approves, or writes evidence
 */
record McpTool(String name, String title, String description, Map<String, Object> inputSchema, boolean readOnly,
               Function<Map<String, Object>, Result> handler) {

    /** Text for the assistant to read; {@code error} marks a tool-level failure the assistant can correct. */
    record Result(String text, boolean error) {
        static Result ok(String text) {
            return new Result(text, false);
        }

        static Result error(String text) {
            return new Result(text, true);
        }
    }

    Map<String, Object> definition() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("name", name);
        d.put("title", title);
        d.put("description", description);
        d.put("inputSchema", inputSchema);
        d.put("annotations", Map.of("readOnlyHint", readOnly, "destructiveHint", false,
                "idempotentHint", readOnly, "openWorldHint", false));
        return d;
    }
}
