package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.CookedFileDto;
import com.eda.FileConverterApp.exceptions.IllegalFileNameFormatException;
import com.eda.FileConverterApp.exceptions.UnsupportedFileExtensionException;
import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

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
    private final JsonConverter jsonConverter;
    @Value("${app.kafka.topics.convertedUrls}")
    String cookedTopic;


    @KafkaListener(topics = "${app.kafka.topics.file-uploads}", groupId = "${spring.kafka.consumer.group-id}")
    public void checkAndProcessRawFile(String message) throws Exception {
        URI uri = URI.create(message);
        String rawFileName = Path.of(uri.getPath()).getFileName().toString();

        UUID fileUUID;
        try {
            fileUUID = extractAndValidateUuid(rawFileName);
            if (inboxRepository.existsById(fileUUID)) {
                log.info("{} is already seen. Aborting downloading.", fileUUID);
                return;
            }
        } catch (IllegalFileNameFormatException ex) {
            var errorDto = ex.getExceptionDto();
            log.error("Illegal file name: {}", errorDto, ex);
            kafkaTemplate.send(cookedTopic, rawFileName, jsonConverter.toJson(errorDto));
            return;
        }

        try {
            List<Path> processedFilePath = fileDownloadingService.processRawFile(uri, message);
            for (Path path : processedFilePath) {
                CookedFileDto cookedFileDto = new CookedFileDto(fileUUID, path);
                OutboxRecord outboxRecord = fileUploadingService.uploadToS3(cookedFileDto);
                idempotencyProviderService.OutboxFileUUID(outboxRecord);
            }

            // Only executes when all files are converted and uploaded successfully
            idempotencyProviderService.InboxFileUUID(fileUUID);

        } catch (UnsupportedFileExtensionException ex) {
            var errorDto = ex.getExceptionDto();
            log.warn("Unsupported file extension: {}", errorDto);
            kafkaTemplate.send(cookedTopic, errorDto.filename(), jsonConverter.toJson(errorDto));
        }
    }


    private UUID extractAndValidateUuid(String rawFileName) {
        int firstDot = rawFileName.indexOf('.');
        int lastDot = rawFileName.lastIndexOf('.');

        if (firstDot <= 0 || lastDot <= firstDot + 1 || lastDot == rawFileName.length() - 1) {
            throw new IllegalFileNameFormatException(rawFileName);
        }

        try {
            return UUID.fromString(rawFileName.substring(0, firstDot));
        } catch (IllegalArgumentException e) {
            throw new IllegalFileNameFormatException(rawFileName);
        }
    }

}