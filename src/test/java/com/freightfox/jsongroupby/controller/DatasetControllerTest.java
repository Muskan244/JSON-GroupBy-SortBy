package com.freightfox.jsongroupby.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freightfox.jsongroupby.dto.InsertRecordResponse;
import com.freightfox.jsongroupby.exception.DatasetNotFoundException;
import com.freightfox.jsongroupby.exception.InvalidQueryParameterException;
import com.freightfox.jsongroupby.service.DatasetService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DatasetController.class)
class DatasetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DatasetService datasetService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/dataset";

    @Nested
    @DisplayName("POST /api/dataset/{datasetName}/record")
    class InsertRecordEndpointTests {

        @Test
        @DisplayName("Should return 201 when record is inserted successfully")
        void shouldReturn201OnSuccessfulInsert() throws Exception {
            Map<String, Object> body = Map.of(
                    "id", 1,
                    "name", "muskan",
                    "age", 30,
                    "department", "Engineering"
            );

            InsertRecordResponse response = InsertRecordResponse.builder()
                    .message("Record added successfully")
                    .dataset("employee_dataset")
                    .recordId(1L)
                    .build();

            when(datasetService.insertRecord(eq("employee_dataset"), any())).thenReturn(response);

            mockMvc.perform(post(BASE_URL + "/employee_dataset/record")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("Record added successfully"))
                    .andExpect(jsonPath("$.dataset").value("employee_dataset"))
                    .andExpect(jsonPath("$.recordId").value(1));
        }

        @Test
        @DisplayName("Should return 400 for invalid JSON body")
        void shouldReturn400ForInvalidJson() throws Exception {
            mockMvc.perform(post(BASE_URL + "/employee_dataset/record")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("invalid json"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Bad Request"));
        }

        @Test
        @DisplayName("Should return 400 for empty request body")
        void shouldReturn400ForEmptyBody() throws Exception {
            when(datasetService.insertRecord(eq("employee_dataset"), any()))
                    .thenThrow(new InvalidQueryParameterException("Request body cannot be empty"));

            mockMvc.perform(post(BASE_URL + "/employee_dataset/record")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Request body cannot be empty"));
        }
    }

    @Nested
    @DisplayName("GET /api/dataset/{datasetName}/query")
    class QueryEndpointTests {

        @Test
        @DisplayName("Should return grouped records when groupBy is provided")
        void shouldReturnGroupedRecords() throws Exception {
            Map<String, Object> response = new LinkedHashMap<>();
            Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
            grouped.put("Engineering", List.of(
                    Map.of("id", 1, "name", "muskan", "department", "Engineering")
            ));
            grouped.put("Marketing", List.of(
                    Map.of("id", 2, "name", "priya", "department", "Marketing")
            ));
            response.put("groupedRecords", grouped);

            when(datasetService.queryDataset("employee_dataset", "department", null, "asc"))
                    .thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/employee_dataset/query")
                            .param("groupBy", "department"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.groupedRecords.Engineering").isArray())
                    .andExpect(jsonPath("$.groupedRecords.Marketing").isArray());
        }

        @Test
        @DisplayName("Should return sorted records when sortBy is provided")
        void shouldReturnSortedRecords() throws Exception {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("sortedRecords", List.of(
                    Map.of("id", 2, "name", "aditi", "age", 25),
                    Map.of("id", 1, "name", "muskan", "age", 30)
            ));

            when(datasetService.queryDataset("employee_dataset", null, "age", "asc"))
                    .thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/employee_dataset/query")
                            .param("sortBy", "age")
                            .param("order", "asc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sortedRecords").isArray())
                    .andExpect(jsonPath("$.sortedRecords[0].age").value(25))
                    .andExpect(jsonPath("$.sortedRecords[1].age").value(30));
        }

        @Test
        @DisplayName("Should return 404 for non-existent dataset")
        void shouldReturn404ForNonExistentDataset() throws Exception {
            when(datasetService.queryDataset("unknown", null, null, "asc"))
                    .thenThrow(new DatasetNotFoundException("unknown"));

            mockMvc.perform(get(BASE_URL + "/unknown/query"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Dataset not found: unknown"));
        }

        @Test
        @DisplayName("Should return 400 for invalid groupBy field")
        void shouldReturn400ForInvalidGroupByField() throws Exception {
            when(datasetService.queryDataset("employee_dataset", "nonexistent", null, "asc"))
                    .thenThrow(new InvalidQueryParameterException("Field 'nonexistent' does not exist in any record of this dataset"));

            mockMvc.perform(get(BASE_URL + "/employee_dataset/query")
                            .param("groupBy", "nonexistent"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").exists());
        }
    }
}
