package com.ftth.batch.dto;

public class FtthLine {

    private String value;
    private String codeType;
    private String sourceFileName;

    public FtthLine(String value, String codeType, String sourceFileName) {
        this.value = value;
        this.codeType = codeType;
        this.sourceFileName = sourceFileName;
    }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getCodeType() { return codeType; }
    public void setCodeType(String codeType) { this.codeType = codeType; }
    public String getSourceFileName() { return sourceFileName; }
    public void setSourceFileName(String sourceFileName) { this.sourceFileName = sourceFileName; }

    @Override
    public String toString() {
        return value + " (" + codeType + ")";
    }
}
