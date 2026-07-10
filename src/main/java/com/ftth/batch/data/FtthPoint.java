package com.ftth.batch.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "FTTH_POINT")
@IdClass(FtthPointPK.class)
public class FtthPoint {

    @Id
    @Column(name = "CODE")
    private String code;

    @Id
    @Column(name = "VALUE_VARCHAR")
    private String valueVarchar;

    public FtthPoint() {
    }

    public FtthPoint(String code, String valueVarchar) {
        this.code = code;
        this.valueVarchar = valueVarchar;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getValueVarchar() { return valueVarchar; }
    public void setValueVarchar(String valueVarchar) { this.valueVarchar = valueVarchar; }
}
