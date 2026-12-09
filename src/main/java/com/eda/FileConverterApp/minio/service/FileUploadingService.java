package com.eda.FileConverterApp.minio.service;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileUploadingService {
    private final FileProcessingService fileProcessingService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topics.file-uploads}")
    private String topicName;

    // add idempotency
    public String uploadToS3AndPublish(MultipartFile file, String bucketName) throws Exception {
        String presignedUrl = fileProcessingService.uploadToS3(file, bucketName);
        kafkaTemplate.send(topicName, presignedUrl);

        return presignedUrl;

    }




}
