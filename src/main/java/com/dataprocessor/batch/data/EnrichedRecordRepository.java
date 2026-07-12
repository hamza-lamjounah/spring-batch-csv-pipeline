package com.dataprocessor.batch.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrichedRecordRepository extends JpaRepository<EnrichedRecord, Long> {

    long countByCode(String code);

    long countByStatut(String statut);

    List<EnrichedRecord> findByCode(String code);
}
