package com.ablmvp.sprintassistant.jira;

import com.ablmvp.sprintassistant.config.JiraProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JiraAgileApiClientTest {

    private WireMockServer wireMock;
    private JiraAgileApiClient client;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();
        JiraProperties props = new JiraProperties(
                "http://localhost:" + wireMock.port() + "/",
                "user@example.com", "secret-token", "PROJ", 1, 1, 5, 10, 30);
        client = new JiraAgileApiClient(props, new ObjectMapper());
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void fetchSprints_followsPagination() throws Exception {
        wireMock.stubFor(get(urlPathEqualTo("/rest/agile/1.0/board/1/sprint"))
                .withQueryParam("startAt", equalTo("0"))
                .willReturn(okJson("{\"startAt\":0,\"maxResults\":1,\"total\":2,\"values\":[{\"id\":\"1\"}]}")));
        wireMock.stubFor(get(urlPathEqualTo("/rest/agile/1.0/board/1/sprint"))
                .withQueryParam("startAt", equalTo("1"))
                .willReturn(okJson("{\"startAt\":1,\"maxResults\":1,\"total\":2,\"values\":[{\"id\":\"2\"}]}")));

        assertThat(client.fetchSprints()).extracting(node -> node.path("id").asText())
                .containsExactly("1", "2");
    }

    @Test
    void fetchIssues_doesNotExposeResponseBodyOnFailure() {
        wireMock.stubFor(get(urlPathEqualTo("/rest/agile/1.0/sprint/11/issue"))
                .willReturn(aResponse().withStatus(401).withBody("token-must-not-leak")));

        assertThatThrownBy(() -> client.fetchIssuesForSprint("11"))
                .isInstanceOf(JiraApiException.class)
                .hasMessageContaining("authentication or permission")
                .hasMessageNotContaining("token-must-not-leak");
    }
}
