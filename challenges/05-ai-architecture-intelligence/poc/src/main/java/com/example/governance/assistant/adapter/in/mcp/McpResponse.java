package com.example.governance.assistant.adapter.in.mcp;

import java.util.Map;

/** HTTP status and JSON body to return; a {@code null} body means no body (202 Accepted for a notification). */
record McpResponse(int status, Map<String, Object> body) {
}
