package com.eda.FileConverterApp.repository;

import com.eda.FileConverterApp.model.OutboxRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxRecord, UUID> {
    List<OutboxRecord> findAllByPublishedAtIsNullAndRetryCountLessThanOrderByCreatedAtAsc(int maxRetries, Pageable pageable);
}
