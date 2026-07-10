package com.ftth.batch.processor;

public class FtthValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String sourceFileName;
    private final String rawValue;

    public FtthValidationException(String errorCode, String message) {
        this(errorCode, message, null, null);
    }

    public FtthValidationException(String errorCode, String message, String sourceFileName, String rawValue) {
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
