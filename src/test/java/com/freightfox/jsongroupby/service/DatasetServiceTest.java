package com.freightfox.jsongroupby.service;

import com.freightfox.jsongroupby.dto.InsertRecordResponse;
import com.freightfox.jsongroupby.entity.DatasetRecord;
import com.freightfox.jsongroupby.exception.DatasetNotFoundException;
import com.freightfox.jsongroupby.exception.InvalidQueryParameterException;
import com.freightfox.jsongroupby.repository.DatasetRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private DatasetRecordRepository repository;

    @InjectMocks
    private DatasetService datasetService;

    private static final String DATASET_NAME = "employee_dataset";

    @Nested
    @DisplayName("Insert Record Tests")
    class InsertRecordTests {

        @Test
        @DisplayName("Should insert a valid record and return success response")
        void shouldInsertValidRecord() {
            Map<String, Object> recordData = new HashMap<>();
            recordData.put("id", 1);
            recordData.put("name", "muskan");
            recordData.put("age", 30);
            recordData.put("department", "Engineering");

            DatasetRecord savedRecord = DatasetRecord.builder()
                    .id(1L)
                    .datasetName(DATASET_NAME)
                    .recordId(1L)
                    .data(recordData)
                    .build();

            when(repository.save(any(DatasetRecord.class))).thenReturn(savedRecord);

            InsertRecordResponse response = datasetService.insertRecord(DATASET_NAME, recordData);

            assertThat(response.getMessage()).isEqualTo("Record added successfully");
            assertThat(response.getDataset()).isEqualTo(DATASET_NAME);
            assertThat(response.getRecordId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw exception when request body is empty")
        void shouldThrowExceptionForEmptyBody() {
            assertThatThrownBy(() -> datasetService.insertRecord(DATASET_NAME, Collections.emptyMap()))
                    .isInstanceOf(InvalidQueryParameterException.class)
                    .hasMessage("Request body cannot be empty");
        }

        @Test
        @DisplayName("Should throw exception when request body is null")
        void shouldThrowExceptionForNullBody() {
            assertThatThrownBy(() -> datasetService.insertRecord(DATASET_NAME, null))
                    .isInstanceOf(InvalidQueryParameterException.class)
                    .hasMessage("Request body cannot be empty");
        }

        @Test
        @DisplayName("Should handle record without id field")
        void shouldHandleRecordWithoutId() {
            Map<String, Object> recordData = new HashMap<>();
            recordData.put("name", "priya");
            recordData.put("department", "Marketing");

            DatasetRecord savedRecord = DatasetRecord.builder()
                    .id(1L)
                    .datasetName(DATASET_NAME)
                    .recordId(null)
                    .data(recordData)
                    .build();

            when(repository.save(any(DatasetRecord.class))).thenReturn(savedRecord);

            InsertRecordResponse response = datasetService.insertRecord(DATASET_NAME, recordData);

            assertThat(response.getMessage()).isEqualTo("Record added successfully");
            assertThat(response.getRecordId()).isNull();
        }
    }

    @Nested
    @DisplayName("Query Dataset - Group By Tests")
    class GroupByTests {

        private List<DatasetRecord> sampleRecords;

        @BeforeEach
        void setUp() {
            Map<String, Object> data1 = Map.of("id", 1, "name", "muskan", "age", 30, "department", "Engineering");
            Map<String, Object> data2 = Map.of("id", 2, "name", "aditi", "age", 25, "department", "Engineering");
            Map<String, Object> data3 = Map.of("id", 3, "name", "priya", "age", 28, "department", "Marketing");

            sampleRecords = List.of(
                    DatasetRecord.builder().id(1L).datasetName(DATASET_NAME).recordId(1L).data(data1).build(),
                    DatasetRecord.builder().id(2L).datasetName(DATASET_NAME).recordId(2L).data(data2).build(),
                    DatasetRecord.builder().id(3L).datasetName(DATASET_NAME).recordId(3L).data(data3).build()
            );
        }

        @Test
        @DisplayName("Should group records by department")
        @SuppressWarnings("unchecked")
        void shouldGroupByDepartment() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            Map<String, Object> result = datasetService.queryDataset(DATASET_NAME, "department", null, null);

            assertThat(result).containsKey("groupedRecords");
            Map<String, List<Map<String, Object>>> grouped =
                    (Map<String, List<Map<String, Object>>>) result.get("groupedRecords");

            assertThat(grouped).containsKeys("Engineering", "Marketing");
            assertThat(grouped.get("Engineering")).hasSize(2);
            assertThat(grouped.get("Marketing")).hasSize(1);
        }

        @Test
        @DisplayName("Should throw exception when groupBy field does not exist")
        void shouldThrowExceptionForNonExistentGroupByField() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            assertThatThrownBy(() -> datasetService.queryDataset(DATASET_NAME, "salary", null, null))
                    .isInstanceOf(InvalidQueryParameterException.class)
                    .hasMessageContaining("salary");
        }
    }

    @Nested
    @DisplayName("Query Dataset - Sort By Tests")
    class SortByTests {

        private List<DatasetRecord> sampleRecords;

        @BeforeEach
        void setUp() {
            Map<String, Object> data1 = Map.of("id", 1, "name", "muskan", "age", 30, "department", "Engineering");
            Map<String, Object> data2 = Map.of("id", 2, "name", "aditi", "age", 25, "department", "Engineering");
            Map<String, Object> data3 = Map.of("id", 3, "name", "priya", "age", 28, "department", "Marketing");

            sampleRecords = List.of(
                    DatasetRecord.builder().id(1L).datasetName(DATASET_NAME).recordId(1L).data(data1).build(),
                    DatasetRecord.builder().id(2L).datasetName(DATASET_NAME).recordId(2L).data(data2).build(),
                    DatasetRecord.builder().id(3L).datasetName(DATASET_NAME).recordId(3L).data(data3).build()
            );
        }

        @Test
        @DisplayName("Should sort records by age ascending")
        @SuppressWarnings("unchecked")
        void shouldSortByAgeAscending() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            Map<String, Object> result = datasetService.queryDataset(DATASET_NAME, null, "age", "asc");

            assertThat(result).containsKey("sortedRecords");
            List<Map<String, Object>> sorted = (List<Map<String, Object>>) result.get("sortedRecords");

            assertThat(sorted).hasSize(3);
            assertThat(sorted.get(0).get("name")).isEqualTo("aditi");
            assertThat(sorted.get(1).get("name")).isEqualTo("priya");
            assertThat(sorted.get(2).get("name")).isEqualTo("muskan");
        }

        @Test
        @DisplayName("Should sort records by age descending")
        @SuppressWarnings("unchecked")
        void shouldSortByAgeDescending() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            Map<String, Object> result = datasetService.queryDataset(DATASET_NAME, null, "age", "desc");

            List<Map<String, Object>> sorted = (List<Map<String, Object>>) result.get("sortedRecords");

            assertThat(sorted.get(0).get("name")).isEqualTo("muskan");
            assertThat(sorted.get(1).get("name")).isEqualTo("priya");
            assertThat(sorted.get(2).get("name")).isEqualTo("aditi");
        }

        @Test
        @DisplayName("Should sort records by name alphabetically")
        @SuppressWarnings("unchecked")
        void shouldSortByNameAscending() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            Map<String, Object> result = datasetService.queryDataset(DATASET_NAME, null, "name", "asc");

            List<Map<String, Object>> sorted = (List<Map<String, Object>>) result.get("sortedRecords");

            assertThat(sorted.get(0).get("name")).isEqualTo("aditi");
            assertThat(sorted.get(1).get("name")).isEqualTo("muskan");
            assertThat(sorted.get(2).get("name")).isEqualTo("priya");
        }

        @Test
        @DisplayName("Should throw exception when sortBy field does not exist")
        void shouldThrowExceptionForNonExistentSortByField() {
            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(sampleRecords);

            assertThatThrownBy(() -> datasetService.queryDataset(DATASET_NAME, null, "salary", "asc"))
                    .isInstanceOf(InvalidQueryParameterException.class)
                    .hasMessageContaining("salary");
        }
    }

    @Nested
    @DisplayName("Query Dataset - Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should throw DatasetNotFoundException for non-existent dataset")
        void shouldThrowExceptionForNonExistentDataset() {
            when(repository.findByDatasetName("unknown")).thenReturn(Collections.emptyList());

            assertThatThrownBy(() -> datasetService.queryDataset("unknown", null, null, null))
                    .isInstanceOf(DatasetNotFoundException.class)
                    .hasMessageContaining("unknown");
        }

        @Test
        @DisplayName("Should return all records when no groupBy or sortBy provided")
        @SuppressWarnings("unchecked")
        void shouldReturnAllRecordsWhenNoParams() {
            Map<String, Object> data1 = Map.of("id", 1, "name", "muskan");
            List<DatasetRecord> records = List.of(
                    DatasetRecord.builder().id(1L).datasetName(DATASET_NAME).recordId(1L).data(data1).build()
            );

            when(repository.findByDatasetName(DATASET_NAME)).thenReturn(records);

            Map<String, Object> result = datasetService.queryDataset(DATASET_NAME, null, null, null);

            assertThat(result).containsKey("records");
            List<Map<String, Object>> returnedRecords = (List<Map<String, Object>>) result.get("records");
            assertThat(returnedRecords).hasSize(1);
        }
    }
}
