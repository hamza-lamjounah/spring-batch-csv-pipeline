package com.dataprocessor.batch.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "IMPORT_RECORD")
@IdClass(ImportRecordPK.class)
public class ImportRecord {

    @Id
    @Column(name = "CODE")
    private String code;

    @Id
    @Column(name = "VALUE_VARCHAR")
    private String valueVarchar;

    @Column(name = "SOURCE_FILE")
    private String sourceFileName;

    public ImportRecord() {
    }

    public ImportRecord(String code, String valueVarchar, String sourceFileName) {
        this.code = code;
        this.valueVarchar = valueVarchar;
        this.sourceFileName = sourceFileName;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getValueVarchar() { return valueVarchar; }
    public void setValueVarchar(String valueVarchar) { this.valueVarchar = valueVarchar; }
    public String getSourceFileName() { return sourceFileName; }
    public void setSourceFileName(String sourceFileName) { this.sourceFileName = sourceFileName; }
}
