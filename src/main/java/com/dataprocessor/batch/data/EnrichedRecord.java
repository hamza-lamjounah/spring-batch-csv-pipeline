package com.dataprocessor.batch.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ENRICHED_RECORD")
public class EnrichedRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "CODE")
    private String code;

    @Column(name = "VALUE_VARCHAR")
    private String valueVarchar;

    @Column(name = "CATEGORY")
    private String category;

    @Column(name = "DATE_TRAITEMENT")
    private String dateTraitement;

    @Column(name = "STATUT")
    private String statut;

    public EnrichedRecord() {
    }

    public EnrichedRecord(String code, String valueVarchar, String category,
                          String dateTraitement, String statut) {
        this.code = code;
        this.valueVarchar = valueVarchar;
        this.category = category;
        this.dateTraitement = dateTraitement;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getValueVarchar() { return valueVarchar; }
    public void setValueVarchar(String valueVarchar) { this.valueVarchar = valueVarchar; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDateTraitement() { return dateTraitement; }
    public void setDateTraitement(String dateTraitement) { this.dateTraitement = dateTraitement; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
