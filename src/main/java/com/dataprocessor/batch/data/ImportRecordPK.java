package com.dataprocessor.batch.data;

import java.io.Serializable;

public class ImportRecordPK implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;
    private String valueVarchar;

    public ImportRecordPK() {
    }

    public ImportRecordPK(String code, String valueVarchar) {
        this.code = code;
        this.valueVarchar = valueVarchar;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getValueVarchar() { return valueVarchar; }
    public void setValueVarchar(String valueVarchar) { this.valueVarchar = valueVarchar; }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((code == null) ? 0 : code.hashCode());
        result = prime * result + ((valueVarchar == null) ? 0 : valueVarchar.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ImportRecordPK other = (ImportRecordPK) obj;
        if (code == null) {
            if (other.code != null) return false;
        } else if (!code.equals(other.code))
            return false;
        if (valueVarchar == null) {
            if (other.valueVarchar != null) return false;
        } else if (!valueVarchar.equals(other.valueVarchar))
            return false;
        return true;
    }
}
