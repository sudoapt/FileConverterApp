package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.model.InboxRecord;
import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import com.eda.FileConverterApp.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IdempotencyProviderService {
    private final InboxRepository inboxRepository;
    private final OutboxRepository outboxRepository;

    public void InboxFileUUID(UUID fileUuid) {
        inboxRepository.save(new InboxRecord(fileUuid));
        log.info("New uuid added to inbox: {}", fileUuid);
    }

    public void OutboxFileUUID(OutboxRecord record) {
        outboxRepository.save(record);
        log.info("Record {} is saved to outbox", record); // writes to created_at

    }



}
