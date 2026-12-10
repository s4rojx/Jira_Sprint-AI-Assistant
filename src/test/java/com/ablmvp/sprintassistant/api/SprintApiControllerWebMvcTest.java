package com.ablmvp.sprintassistant.api;

import com.ablmvp.sprintassistant.jira.JiraDataService;
import com.ablmvp.sprintassistant.metrics.SprintAIAnalyzer;
import com.ablmvp.sprintassistant.metrics.SprintMetricsService;
import com.ablmvp.sprintassistant.snapshots.SprintSnapshotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SprintApiController.class)
class SprintApiControllerWebMvcTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private JiraDataService jiraDataService;

    @MockBean
    private SprintMetricsService metricsService;

    @MockBean
    private SprintAIAnalyzer aiAnalyzer;

    @MockBean
    private SprintSnapshotService snapshotService;

    @Test
    void refreshClearsJiraCacheAndReturnsNoContent() throws Exception {
        mvc.perform(post("/api/v1/sprints/refresh"))
                .andExpect(status().isNoContent());

        verify(jiraDataService).invalidateCache();
    }
}
