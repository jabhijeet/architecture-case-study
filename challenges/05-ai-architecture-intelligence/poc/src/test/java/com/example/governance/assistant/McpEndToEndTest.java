package com.example.governance.assistant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** An assistant connects over MCP, drafts a manifest, and pre-checks it, through the real Spring wiring. */
@SpringBootTest(properties = {"governance.ai.mode=recorded", "governance.clock=2026-12-04T12:00:00Z"})
@AutoConfigureMockMvc
class McpEndToEndTest {

    private static final String VERSION = "2026-07-28";
    private static final String META = "\"_meta\":{\"io.modelcontextprotocol/protocolVersion\":\"" + VERSION + "\"}";

    @Autowired
    private MockMvc mvc;

    @Test
    void draftManifestTool_returnsCitedProposalsAndConfirmsNothing() throws Exception {
        mvc.perform(call("draft_manifest", "{\"document_name\":\"portfolio-risk-service\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.resultType").value("complete"))
                .andExpect(jsonPath("$.result.isError").value(false))
                .andExpect(jsonPath("$.result.content[0].text", containsString("hosting.region = eu-central")))
                .andExpect(jsonPath("$.result.content[0].text", containsString("Nothing is confirmed")));
    }

    @Test
    void precheckTool_usesTheVendorRegisterAndExceptionRegister() throws Exception {
        String fields = "{\"solution\":\"portfolio-risk-service\",\"fields\":{"
                + "\"hosting.model\":\"public-cloud\",\"hosting.region\":\"eu-central\","
                + "\"data.classification\":\"confidential\",\"security.encryption_at_rest\":\"true\","
                + "\"dependencies.third_parties\":\"VND-017\",\"resilience.criticality\":\"important\","
                + "\"resilience.rto_hours\":\"4\"}}";

        mvc.perform(call("precheck_manifest", fields))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.content[0].text", containsString("Would the gate proceed? proceed")))
                .andExpect(jsonPath("$.result.content[0].text", containsString("RES-004 v1.1.0: exception")))
                .andExpect(jsonPath("$.result.content[0].text", containsString("EXC-0007")));
    }

    @Test
    void getIsNotOffered() throws Exception {
        mvc.perform(get("/mcp")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void foreignOriginIsRefused() throws Exception {
        mvc.perform(call("list_rules", "{}").header("Origin", "https://attacker.example"))
                .andExpect(status().isForbidden());
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder call(
            String tool, String arguments) {
        return post("/mcp").contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .header("MCP-Protocol-Version", VERSION)
                .header("Mcp-Method", "tools/call")
                .header("Mcp-Name", tool)
                .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\"" + tool
                        + "\",\"arguments\":" + arguments + "," + META + "}}");
    }
}
