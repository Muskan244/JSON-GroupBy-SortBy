package com.freightfox.jsongroupby.dto;

public class InsertRecordResponse {

    private final String message;
    private final String dataset;
    private final Long recordId;

    public InsertRecordResponse(String message, String dataset, Long recordId) {
        this.message = message;
        this.dataset = dataset;
        this.recordId = recordId;
    }

    public String getMessage() { return message; }
    public String getDataset() { return dataset; }
    public Long getRecordId() { return recordId; }

    public static InsertRecordResponseBuilder builder() {
        return new InsertRecordResponseBuilder();
    }

    public static class InsertRecordResponseBuilder {
        private String message;
        private String dataset;
        private Long recordId;

        public InsertRecordResponseBuilder message(String message) { this.message = message; return this; }
        public InsertRecordResponseBuilder dataset(String dataset) { this.dataset = dataset; return this; }
        public InsertRecordResponseBuilder recordId(Long recordId) { this.recordId = recordId; return this; }

        public InsertRecordResponse build() {
            return new InsertRecordResponse(message, dataset, recordId);
        }
    }
}
