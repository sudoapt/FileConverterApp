package com.eda.FileConverterApp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox")
@NoArgsConstructor
@Getter
public class InboxRecord {
    @Id
    @Column(name = "event_uuid", updatable = false)
    private UUID eventUUID;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public InboxRecord(UUID eventUUID) {
        this.eventUUID = eventUUID;
        this.processedAt = Instant.now();
    }

}
