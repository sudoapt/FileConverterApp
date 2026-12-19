package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.CookedFileDto;
import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import com.eda.FileConverterApp.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessingManager {

    private final FileDownloadingService fileDownloadingService;
    private final FileUploadingService fileUploadingService;
    private final InboxRepository inboxRepository;
    private final IdempotencyProviderService idempotencyProviderService;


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

        // download from s3 and convert
        Path processedFilePath = fileDownloadingService.processRawFile(uri, message);

        CookedFileDto cookedFileDto = new CookedFileDto(fileUuid, processedFilePath);
        //
        // upload to s3
        OutboxRecord outboxRecord = fileUploadingService.uploadToS3(cookedFileDto);
        // @Transcational inbox converted uuid and outbox (created_at)
        idempotencyProviderService.InboxFileUUID(fileUuid);
        idempotencyProviderService.OutboxFileUUID(outboxRecord);
        // push to kafka
        // outbox created_at
        // made by OutboxRelay


    }

//    public UUID convertingProcessPipeline(String presignedUrl) throws Exception {
//        CookedFileDto cookedFileDto = fileDownloadingService.checkAndDownloadFromS3(presignedUrl);
//        if (cookedFileDto == null) {
//            return null;
//        }
//
//        UUID fileUuid = cookedFileDto.fileUuid();
//        fileUploadingService.uploadToS3AndQue(cookedFileDto);
//
//        return fileUuid;
//    }

}