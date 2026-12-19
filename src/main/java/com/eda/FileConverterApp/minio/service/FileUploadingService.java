package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.CookedFileDto;
import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.OutboxRepository;
import com.eda.FileConverterApp.utils.PresignedDownloadUrl;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadingService {
    private final MinioClient minioClient;
    private final PresignedDownloadUrl presignedDownloadUrl;
    private final OutboxRepository outboxRepository;

    @Value("${spring.minio.bucket}")
    String bucketName;

    @Value("${app.kafka.topics.convertedUrls}")
    String cookedTopic;

    public OutboxRecord uploadToS3(CookedFileDto cookedFileDto) {
        if (cookedFileDto == null || cookedFileDto.fileUuid() == null || cookedFileDto.filePath() == null) {
            throw new IllegalArgumentException("RawFileRecord, fileUuid, and filePath must be provided");
        }
        UUID fileUUID = cookedFileDto.fileUuid();
        Path filePath = cookedFileDto.filePath();
        String fileName = filePath.getFileName().toString();


        try {
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );

            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

            minioClient.uploadObject(
                    UploadObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .filename(filePath.toString())
                            .build()
            );

            String presignedUrl = presignedDownloadUrl.makeUrl(fileName, bucketName);
            return new OutboxRecord(fileUUID, cookedTopic, presignedUrl);

        } catch (Exception e) {
            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
        }

    }

//    @Transactional
//    public void uploadToS3AndQue(CookedFileDto cookedFileDto) throws Exception {
//        if (cookedFileDto == null || cookedFileDto.fileUuid() == null || cookedFileDto.filePath() == null) {
//            throw new IllegalArgumentException("RawFileRecord, fileUuid, and filePath must be provided");
//        }
//
//
//        UUID fileUUID = cookedFileDto.fileUuid();
//        Path filePath = cookedFileDto.filePath();
//        String fileName = filePath.getFileName().toString();
//
//
//        try {
//            boolean bucketExists = minioClient.bucketExists(
//                    BucketExistsArgs.builder().bucket(bucketName).build()
//            );
//
//            if (!bucketExists) {
//                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
//            }
//
//            minioClient.uploadObject(
//                    UploadObjectArgs.builder()
//                            .bucket(bucketName)
//                            .object(fileName)
//                            .filename(filePath.toString())
//                            .build()
//            );
//
//
//            String presignedUrl = presignedDownloadUrl.makeUrl(fileName, bucketName);
//
//            OutboxRecord record = new OutboxRecord(fileUUID, cookedTopic, presignedUrl);
//
//            log.info("The {} is uploaded to the bucket {}.\nReusable URL: {}.", fileName, bucketName, presignedUrl);
//            log.info("Event with the uuid {} is saved to outbox", fileUUID);
//            outboxRepository.save(record);
//
////            return presignedUrl;
//        } catch (Exception e) {
//            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
//        }
//
//    }




}