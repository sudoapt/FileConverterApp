package com.eda.FileConverterApp.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox")
@NoArgsConstructor
@Getter
public class OutboxRecord {
    @Id
    @Column(name = "event_uuid", updatable = false)
    private UUID eventUUID;

    @Column(name="kafka_topic")
    private String kafkaTopic;

    @Column(name="payload", length = 2048)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Setter
    @Column(name = "published_at")
    private Timestamp publishedAt;

    @Setter
    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;


    public OutboxRecord(UUID eventUUID, String kafkaTopic, String payload) {
        this.eventUUID = eventUUID;
        this.kafkaTopic = kafkaTopic;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

}
