package com.dataprocessor.batch.processor;

public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String sourceFileName;
    private final String rawValue;

    public ValidationException(String errorCode, String message) {
        this(errorCode, message, null, null);
    }

    public ValidationException(String errorCode, String message, String sourceFileName, String rawValue) {
        super(message);
        this.errorCode = errorCode;
        this.sourceFileName = sourceFileName;
        this.rawValue = rawValue;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getSourceFileName() {
        return sourceFileName;
    }

    public String getRawValue() {
        return rawValue;
    }
}
