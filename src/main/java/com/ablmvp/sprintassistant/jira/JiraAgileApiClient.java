package com.ablmvp.sprintassistant.jira;

import com.ablmvp.sprintassistant.config.JiraProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Thin wrapper over the JIRA Agile REST API (board/sprint endpoints).
 * Uses Java 21 java.net.http.HttpClient — no extra dependency required.
 */
@Component
public class JiraAgileApiClient {

    private final JiraProperties props;
    private final HttpClient http;
    private final ObjectMapper mapper;
    private final String authHeader;

    public JiraAgileApiClient(JiraProperties props, ObjectMapper mapper) {
        this.props = props;
        this.mapper = mapper;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(props.connectTimeoutSeconds()))
                .build();
        String credentials = props.username() + ":" + props.apiToken();
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    /** GET /rest/agile/1.0/board/{boardId}/sprint */
    public List<JsonNode> fetchSprints() throws Exception {
        List<JsonNode> sprints = new ArrayList<>();
        int startAt = 0;
        while (true) {
            String url = props.baseUrl()
                    + "/rest/agile/1.0/board/" + props.boardId() + "/sprint"
                    + "?startAt=" + startAt + "&maxResults=" + props.maxResults();
            JsonNode body = get(url);
            for (JsonNode n : body.path("values")) sprints.add(n);
            int pageCount = body.path("values").size();
            if (!hasNextPage(body, startAt, pageCount, props.maxResults(), sprints.size())) break;
            startAt += pageCount;
        }
        return sprints;
    }

    /** GET /rest/agile/1.0/sprint/{sprintId}/issue */
    public List<JsonNode> fetchIssuesForSprint(String sprintId) throws Exception {
        List<JsonNode> issues = new ArrayList<>();
        int startAt = 0;
        while (true) {
            String url = props.baseUrl()
                    + "/rest/agile/1.0/sprint/" + URLEncoder.encode(sprintId, StandardCharsets.UTF_8) + "/issue"
                    + "?startAt=" + startAt + "&maxResults=" + props.maxResults()
                    + "&fields=summary,status,issuetype,priority,assignee,reporter,"
                    + "customfield_10016,customfield_10028,customfield_10020,"
                    + "timetracking,created,updated,resolutiondate,labels";
            JsonNode body = get(url);
            for (JsonNode n : body.path("issues")) issues.add(n);
            int pageCount = body.path("issues").size();
            if (!hasNextPage(body, startAt, pageCount, props.maxResults(), issues.size())) break;
            startAt += pageCount;
        }
        return issues;
    }

    private boolean hasNextPage(JsonNode body, int startAt, int pageCount, int requestedPageSize, int loaded) {
        if (body.has("isLast")) return !body.path("isLast").asBoolean(true);
        int total = body.path("total").asInt(-1);
        return total >= 0 ? startAt + pageCount < total : pageCount == requestedPageSize && loaded > startAt;
    }

    private JsonNode get(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(props.requestTimeoutSeconds()))
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = http.send(request,
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new JiraApiException("JIRA request failed with HTTP " + response.statusCode()
                    + " (" + classify(response.statusCode()) + ")", response.statusCode());
        }
        return mapper.readTree(response.body());
    }

    private String classify(int status) {
        return switch (status) {
            case 401, 403 -> "authentication or permission";
            case 404 -> "board, sprint, or endpoint not found";
            case 429 -> "rate limited";
            default -> status >= 500 ? "JIRA unavailable" : "invalid response";
        };
    }
}
