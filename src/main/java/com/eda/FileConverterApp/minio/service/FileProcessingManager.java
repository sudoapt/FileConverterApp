package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.CookedFileDto;
import com.eda.FileConverterApp.dto.UnsupportedExtensionDto;
import com.eda.FileConverterApp.exceptions.UnsupportedFileExtensionException;
import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessingManager {

    private final FileDownloadingService fileDownloadingService;
    private final FileUploadingService fileUploadingService;
    private final InboxRepository inboxRepository;
    private final IdempotencyProviderService idempotencyProviderService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Value("${app.kafka.topics.convertedUrls}")
    String cookedTopic;


    @KafkaListener(topics = "${app.kafka.topics.file-uploads}", groupId = "${spring.kafka.consumer.group-id}")
    public void checkAndProcessRawFile(String message) throws Exception {
        URI uri = URI.create(message);
        String rawFileName = Path.of(uri.getPath()).getFileName().toString();

        int firstDot = rawFileName.indexOf('.');
        if (firstDot <= 0) {
            throw new IllegalArgumentException("Invalid filename format: " + rawFileName);
        }

        UUID fileUuid = UUID.fromString(rawFileName.substring(0, firstDot));
        // check if not in Inbox
        if (inboxRepository.existsById(fileUuid)) {
            log.info("{} is already seen. Aborting downloading.", fileUuid);
            return;
        }

        try {
            List<Path> processedFilePath = fileDownloadingService.processRawFile(uri, message);
            for (Path path : processedFilePath) {
                CookedFileDto cookedFileDto = new CookedFileDto(fileUuid, path);
                OutboxRecord outboxRecord = fileUploadingService.uploadToS3(cookedFileDto);
                idempotencyProviderService.OutboxFileUUID(outboxRecord);

            }
        } catch (UnsupportedFileExtensionException ex) {
            UnsupportedExtensionDto dto = ex.getExceptionDto();

            String jsonPayload = objectMapper.writeValueAsString(dto);
            kafkaTemplate.send(cookedTopic, dto.filename(), jsonPayload);
        }
        idempotencyProviderService.InboxFileUUID(fileUuid);


    }

}