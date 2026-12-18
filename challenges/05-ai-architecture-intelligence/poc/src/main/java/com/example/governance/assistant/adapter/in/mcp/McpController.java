package com.example.governance.assistant.adapter.in.mcp;

import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import com.example.governance.assistant.application.port.in.DraftManifestUseCase;
import com.example.governance.assistant.application.port.in.GovernanceQueryUseCase;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

/**
 * MCP Streamable HTTP endpoint at {@code /mcp}, answering each request with a single JSON response (no streaming
 * is needed: every tool returns at once). Any MCP-capable assistant can connect; see the proof of concept README.
 */
@RestController
class McpController {

    private static final Logger log = LoggerFactory.getLogger(McpController.class);

    private final McpProtocolHandler handler;

    McpController(GovernanceQueryUseCase governance, DraftManifestUseCase drafting, AssessDesignGateUseCase gate,
                  ExampleCatalogue examples) {
        this.handler = new McpProtocolHandler(new GovernanceTools(governance, drafting, gate, examples).all(),
                "architecture-governance", "1.0.0");
    }

    @PostMapping(path = "/mcp", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> post(@RequestBody(required = false) Map<String, Object> body,
                                             @RequestHeader HttpHeaders headers) {
        String origin = headers.getFirst(HttpHeaders.ORIGIN);
        McpResponse response = McpProtocolHandler.isAllowedOrigin(origin)
                ? handler.handle(body, name -> Optional.ofNullable(headers.getFirst(name)))
                : McpProtocolHandler.forbiddenOrigin(origin);
        if (body != null) {
            log.info("MCP {} {} -> {}", body.get("method"),
                    McpProtocolHandler.map(body.get("params")).getOrDefault("name", ""), response.status());
        }
        if (response.body() == null) {
            return ResponseEntity.status(response.status()).build();
        }
        return ResponseEntity.status(response.status()).contentType(MediaType.APPLICATION_JSON).body(response.body());
    }

    /** No server-initiated stream is offered, which the transport allows by answering GET with 405. */
    @GetMapping("/mcp")
    ResponseEntity<Void> stream() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).header(HttpHeaders.ALLOW, "POST").build();
    }
}
