package com.eda.FileConverterApp.minio.service;

import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class FileDownloadingService {

    private final FileProcessingService processingService;

    @KafkaListener(topics = "${app.kafka.topics.file-uploads}", groupId = "file-converter-group")
    public void downloadFromS3(String presignedUrl) throws MinioException, IOException, InterruptedException {
//        processingService.downloadFromS3(presignedUrl);

        System.out.printf("Received message: %s",  processingService.downloadFromS3(presignedUrl));
    }

}
