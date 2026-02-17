package com.freightfox.jsongroupby.service;

import com.freightfox.jsongroupby.dto.InsertRecordResponse;
import com.freightfox.jsongroupby.entity.DatasetRecord;
import com.freightfox.jsongroupby.exception.DatasetNotFoundException;
import com.freightfox.jsongroupby.exception.InvalidQueryParameterException;
import com.freightfox.jsongroupby.repository.DatasetRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DatasetService {

    private final DatasetRecordRepository repository;

    public DatasetService(DatasetRecordRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public InsertRecordResponse insertRecord(String datasetName, Map<String, Object> recordData) {
        if (recordData == null || recordData.isEmpty()) {
            throw new InvalidQueryParameterException("Request body cannot be empty");
        }

        Long recordId = extractRecordId(recordData);

        DatasetRecord record = DatasetRecord.builder()
                .datasetName(datasetName)
                .recordId(recordId)
                .data(recordData)
                .build();

        DatasetRecord saved = repository.save(record);

        return InsertRecordResponse.builder()
                .message("Record added successfully")
                .dataset(datasetName)
                .recordId(saved.getRecordId())
                .build();
    }

    public Map<String, Object> queryDataset(String datasetName, String groupBy, String sortBy, String order) {
        List<DatasetRecord> records = repository.findByDatasetName(datasetName);

        if (records.isEmpty()) {
            throw new DatasetNotFoundException(datasetName);
        }

        List<Map<String, Object>> dataList = records.stream()
                .map(DatasetRecord::getData)
                .collect(Collectors.toList());

        if (groupBy != null && !groupBy.isBlank()) {
            return buildGroupByResponse(dataList, groupBy);
        }

        if (sortBy != null && !sortBy.isBlank()) {
            return buildSortByResponse(dataList, sortBy, order);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("records", dataList);
        return response;
    }

    private Map<String, Object> buildGroupByResponse(List<Map<String, Object>> dataList, String groupBy) {
        validateFieldExists(dataList, groupBy);

        Map<String, List<Map<String, Object>>> grouped = dataList.stream()
                .collect(Collectors.groupingBy(
                        record -> String.valueOf(record.getOrDefault(groupBy, "null")),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("groupedRecords", grouped);
        return response;
    }

    private Map<String, Object> buildSortByResponse(List<Map<String, Object>> dataList, String sortBy, String order) {
        validateFieldExists(dataList, sortBy);

        boolean ascending = !"desc".equalsIgnoreCase(order);

        List<Map<String, Object>> sorted = new ArrayList<>(dataList);
        sorted.sort(buildComparator(sortBy, ascending));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sortedRecords", sorted);
        return response;
    }

    private Comparator<Map<String, Object>> buildComparator(String field, boolean ascending) {
        Comparator<Map<String, Object>> comparator = (a, b) -> {
            Object valA = a.get(field);
            Object valB = b.get(field);

            if (valA == null && valB == null) return 0;
            if (valA == null) return 1;
            if (valB == null) return -1;

            if (valA instanceof Number && valB instanceof Number) {
                return Double.compare(((Number) valA).doubleValue(), ((Number) valB).doubleValue());
            }

            return String.valueOf(valA).compareToIgnoreCase(String.valueOf(valB));
        };

        return ascending ? comparator : comparator.reversed();
    }

    private void validateFieldExists(List<Map<String, Object>> dataList, String field) {
        boolean fieldExists = dataList.stream().anyMatch(record -> record.containsKey(field));
        if (!fieldExists) {
            throw new InvalidQueryParameterException("Field '" + field + "' does not exist in any record of this dataset");
        }
    }

    private Long extractRecordId(Map<String, Object> recordData) {
        Object idValue = recordData.get("id");
        if (idValue == null) {
            return null;
        }
        if (idValue instanceof Number) {
            return ((Number) idValue).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(idValue));
        } catch (NumberFormatException e) {
            throw new InvalidQueryParameterException("'id' field must be a valid number");
        }
    }
}
