package com.example.governance.assistant.adapter.in.mcp;

import com.example.governance.assistant.adapter.out.rules.YamlRuleBundleSource;
import com.example.governance.assistant.application.EvidenceNotFoundException;
import com.example.governance.assistant.application.GovernanceQueryService;
import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.application.port.out.SolutionCatalogue;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.evaluation.LabelledDocument;
import com.example.governance.assistant.domain.tollgate.EvidenceRecord;
import com.example.governance.assistant.domain.tollgate.Solution;
import com.example.governance.assistant.domain.tollgate.TollgateEvaluator;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class McpProtocolHandlerTest {

    private static final String MODERN = McpProtocolHandler.MODERN_VERSION;

    private final McpProtocolHandler handler = new McpProtocolHandler(new GovernanceTools(
            new GovernanceQueryService(new OneSolution(), new YamlRuleBundleSource(Path.of("examples", "rules")),
                    id -> Optional.ofNullable(Map.of("VND-017", "approved").get(id)),
                    solution -> List.of(), new TollgateEvaluator(),
                    Clock.fixed(Instant.parse("2026-12-04T12:00:00Z"), ZoneOffset.UTC)),
            document -> {
                throw new UnsupportedOperationException("not used in this test");
            },
            new NoEvidence(), new NoExamples()).all(), "architecture-governance", "1.0.0");

    @Test
    void legacyInitialize_returnsNegotiatedVersionAndToolsCapability() {
        McpResponse r = handler.handle(request(1, "initialize", Map.of("protocolVersion", "2025-06-18")), Map.of());

        assertThat(r.status()).isEqualTo(200);
        assertThat(result(r).get("protocolVersion")).isEqualTo("2025-06-18");
        assertThat(map(result(r).get("capabilities")).containsKey("tools")).isEqualTo(true);
    }

    @Test
    void legacyInitialize_withUnknownVersion_offersLatestLegacyVersion() {
        McpResponse r = handler.handle(request(1, "initialize", Map.of("protocolVersion", "2024-11-05")), Map.of());

        assertThat(result(r).get("protocolVersion")).isEqualTo("2025-11-25");
    }

    @Test
    void notification_isAcceptedWithoutBody() {
        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("jsonrpc", "2.0");
        notification.put("method", "notifications/initialized");

        McpResponse r = handler.handle(notification, Map.of());

        assertThat(r.status()).isEqualTo(202);
        assertThat(r.body()).isNull();
    }

    @Test
    void modernDiscover_advertisesTheSupportedVersion() {
        McpResponse r = handler.handle(modern(1, "server/discover", new HashMap<>()), headers("server/discover", null));

        assertThat(r.status()).isEqualTo(200);
        assertThat(result(r).get("resultType")).isEqualTo("complete");
        assertThat(result(r).get("supportedVersions")).isEqualTo(List.of(MODERN));
    }

    @Test
    void modernRequest_withMismatchedMethodHeader_isRejected() {
        McpResponse r = handler.handle(modern(1, "tools/list", new HashMap<>()), headers("tools/call", null));

        assertThat(r.status()).isEqualTo(400);
        assertThat(error(r).get("code")).isEqualTo(McpProtocolHandler.HEADER_MISMATCH);
    }

    @Test
    void modernRequest_withUnknownVersion_listsSupportedVersions() {
        Map<String, Object> params = new HashMap<>();
        params.put("_meta", Map.of(McpProtocolHandler.META_VERSION, "1900-01-01"));
        Map<String, String> h = new HashMap<>(headers("tools/list", null));
        h.put("MCP-Protocol-Version", "1900-01-01");

        McpResponse r = handler.handle(request(1, "tools/list", params), h);

        assertThat(r.status()).isEqualTo(400);
        assertThat(error(r).get("code")).isEqualTo(McpProtocolHandler.UNSUPPORTED_PROTOCOL_VERSION);
        assertThat(map(error(r).get("data")).get("requested")).isEqualTo("1900-01-01");
    }

    @Test
    void toolsList_offersNoToolThatTakesAHumanDecision() {
        McpResponse r = handler.handle(modern(1, "tools/list", new HashMap<>()), headers("tools/list", null));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> tools = (List<Map<String, Object>>) result(r).get("tools");
        assertThat(tools).extracting(t -> t.get("name")).containsExactly("list_rules", "explain_rule",
                "list_manifest_fields", "precheck_manifest", "draft_manifest", "get_evidence");
    }

    @Test
    void precheck_withMissingFacts_returnsInsufficientInformationAndBlocks() {
        Map<String, Object> args = Map.of("solution", "portfolio-risk-service", "fields", Map.of(
                "data.classification", "confidential", "security.encryption_at_rest", "true",
                "hosting.model", "public-cloud", "hosting.region", "eu-central",
                "dependencies.third_parties", "VND-017"));

        McpResponse r = handler.handle(call(2, "precheck_manifest", args), headers("tools/call", "precheck_manifest"));

        assertThat(result(r).get("isError")).isEqualTo(false);
        assertThat(text(r)).contains("ADVISORY", "Would the gate proceed? blocked",
                "SEC-001 v1.2.0: pass", "RES-004 v1.1.0: insufficient-information");
    }

    @Test
    void precheck_withInvalidValue_isAToolErrorTheAssistantCanFix() {
        Map<String, Object> args = Map.of("solution", "x", "fields", Map.of("hosting.model", "mainframe"));

        McpResponse r = handler.handle(call(2, "precheck_manifest", args), headers("tools/call", "precheck_manifest"));

        assertThat(result(r).get("isError")).isEqualTo(true);
        assertThat(text(r)).contains("hosting.model", "public-cloud");
    }

    @Test
    void precheck_forSolutionNotInCatalogue_isAToolError() {
        Map<String, Object> args = Map.of("solution", "renamed-copy-of-risk-service",
                "fields", Map.of("hosting.model", "public-cloud"));

        McpResponse r = handler.handle(call(2, "precheck_manifest", args), headers("tools/call", "precheck_manifest"));

        assertThat(result(r).get("isError")).isEqualTo(true);
        assertThat(text(r)).contains("Unknown solution 'renamed-copy-of-risk-service'", "portfolio-risk-service");
    }

    @Test
    void explainRule_showsTheExceptionPolicyTheGateEnforces() {
        McpResponse r = handler.handle(call(3, "explain_rule", Map.of("rule_id", "RES-004")),
                headers("tools/call", "explain_rule"));

        assertThat(text(r)).contains("approved by head-of-operational-resilience for at most 180 days",
                "In force from: 2026-10-01; owner review due by 2027-10-01");
    }

    @Test
    void explainRule_givesOwnerScopeAndExceptionPolicy() {
        McpResponse r = handler.handle(call(3, "explain_rule", Map.of("rule_id", "data-002")),
                headers("tools/call", "explain_rule"));

        assertThat(text(r)).contains("DATA-002 v1.0.0", "chief-data-officer",
                "hosting.model is public-cloud and data.classification is one of", "Exceptions: not allowed");
    }

    @Test
    void unknownTool_isAJsonRpcError() {
        McpResponse r = handler.handle(call(4, "finalize_manifest", Map.of()), headers("tools/call", "finalize_manifest"));

        assertThat(error(r).get("code")).isEqualTo(McpProtocolHandler.INVALID_PARAMS);
    }

    @Test
    void legacyToolCall_hasNoResultType() {
        Map<String, Object> params = new HashMap<>();
        params.put("name", "list_rules");
        params.put("arguments", Map.of());

        McpResponse r = handler.handle(request(5, "tools/call", params), Map.of("MCP-Protocol-Version", "2025-11-25"));

        assertThat(result(r).containsKey("resultType")).isEqualTo(false);
        assertThat(text(r)).contains("governance-rules@1.4.0", "TPR-003 v2.1.0");
    }

    @Test
    void origin_onlyLocalhostOrNoneIsAllowed() {
        assertThat(McpProtocolHandler.isAllowedOrigin(null)).isEqualTo(true);
        assertThat(McpProtocolHandler.isAllowedOrigin("http://localhost:6274")).isEqualTo(true);
        assertThat(McpProtocolHandler.isAllowedOrigin("http://127.0.0.1:8080")).isEqualTo(true);
        assertThat(McpProtocolHandler.isAllowedOrigin("https://attacker.example")).isEqualTo(false);
    }

    private static Map<String, Object> request(Object id, String method, Map<String, Object> params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("id", id);
        body.put("method", method);
        body.put("params", params);
        return body;
    }

    private static Map<String, Object> modern(Object id, String method, Map<String, Object> params) {
        params.put("_meta", Map.of(McpProtocolHandler.META_VERSION, MODERN));
        return request(id, method, params);
    }

    private static Map<String, Object> call(Object id, String tool, Map<String, Object> arguments) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", tool);
        params.put("arguments", arguments);
        return modern(id, "tools/call", params);
    }

    private static Map<String, String> headers(String method, String name) {
        Map<String, String> h = new HashMap<>();
        h.put("MCP-Protocol-Version", MODERN);
        h.put("Mcp-Method", method);
        if (name != null) {
            h.put("Mcp-Name", name);
        }
        return h;
    }

    private static Map<String, Object> result(McpResponse r) {
        return map(r.body().get("result"));
    }

    private static Map<String, Object> error(McpResponse r) {
        return map(r.body().get("error"));
    }

    @SuppressWarnings("unchecked")
    private static String text(McpResponse r) {
        List<Map<String, Object>> content = (List<Map<String, Object>>) result(r).get("content");
        return content.get(0).get("text").toString();
    }

    private static Map<String, Object> map(Object o) {
        return McpProtocolHandler.map(o);
    }

    private static final class NoEvidence implements AssessDesignGateUseCase {
        public EvidenceRecord assessDesignGate(String draftId, String solutionId) {
            throw new UnsupportedOperationException();
        }

        public EvidenceRecord evidence(String evidenceId) {
            throw new EvidenceNotFoundException(evidenceId);
        }
    }

    private static final class OneSolution implements SolutionCatalogue {
        private final Solution solution = new Solution("portfolio-risk-service", "Portfolio risk service",
                "risk-engineering", List.of("architect.a"));

        public Optional<Solution> find(String solutionId) {
            return solution.id().equals(solutionId) ? Optional.of(solution) : Optional.empty();
        }

        public List<Solution> all() {
            return List.of(solution);
        }
    }

    private static final class NoExamples implements ExampleCatalogue {
        public List<LabelledDocument> labelledDocuments() {
            return List.of();
        }

        public Optional<DesignDocument> document(String name) {
            return Optional.empty();
        }
    }
}
