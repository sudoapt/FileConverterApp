package com.eda.FileConverterApp.repository;

import com.eda.FileConverterApp.model.InboxRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InboxRepository extends JpaRepository<InboxRecord, UUID> {
}
