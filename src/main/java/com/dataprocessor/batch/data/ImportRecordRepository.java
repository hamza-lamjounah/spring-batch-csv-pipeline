package com.dataprocessor.batch.data;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportRecordRepository
        extends JpaRepository<ImportRecord, ImportRecordPK> {

}
