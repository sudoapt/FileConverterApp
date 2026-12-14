package com.eda.FileConverterApp.minio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileProcessingManager {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final FileDownloadingService fileDownloadingService;
    private final FileUploadingService fileUploadingService;


    @Value("${app.kafka.topics.file-uploads}")
    private String topicName;

    @KafkaListener(topics = "${app.kafka.topics.file-uploads}", groupId = "file-converter-group")
    public void downloadFromS3(String presignedUrl) throws Exception {
        fileDownloadingService.checkAndDownloadFromS3(presignedUrl);
    }


    // add idempotency
    public String uploadToS3AndPublish(MultipartFile file, String bucketName) throws Exception {
        String presignedUrl = fileUploadingService.uploadToS3(file, bucketName);
        kafkaTemplate.send(topicName, presignedUrl);

        return presignedUrl;

    }

}