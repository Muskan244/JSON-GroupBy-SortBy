package com.freightfox.jsongroupby.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "dataset_records", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"dataset_name", "record_id"})
})
public class DatasetRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dataset_name", nullable = false)
    private String datasetName;

    @Column(name = "record_id")
    private Long recordId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> data;

    public DatasetRecord() {
    }

    public DatasetRecord(Long id, String datasetName, Long recordId, Map<String, Object> data) {
        this.id = id;
        this.datasetName = datasetName;
        this.recordId = recordId;
        this.data = data;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }

    public static DatasetRecordBuilder builder() {
        return new DatasetRecordBuilder();
    }

    public static class DatasetRecordBuilder {
        private Long id;
        private String datasetName;
        private Long recordId;
        private Map<String, Object> data;

        public DatasetRecordBuilder id(Long id) { this.id = id; return this; }
        public DatasetRecordBuilder datasetName(String datasetName) { this.datasetName = datasetName; return this; }
        public DatasetRecordBuilder recordId(Long recordId) { this.recordId = recordId; return this; }
        public DatasetRecordBuilder data(Map<String, Object> data) { this.data = data; return this; }

        public DatasetRecord build() {
            return new DatasetRecord(id, datasetName, recordId, data);
        }
    }
}
