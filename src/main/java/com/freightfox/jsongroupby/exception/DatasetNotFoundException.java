package com.freightfox.jsongroupby.exception;

public class DatasetNotFoundException extends RuntimeException {

    public DatasetNotFoundException(String datasetName) {
        super("Dataset not found: " + datasetName);
    }
}
