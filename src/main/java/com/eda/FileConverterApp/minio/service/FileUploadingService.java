package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.utils.PresignedDownloadUrl;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadingService {
    private final MinioClient minioClient;
    private final PresignedDownloadUrl presignedDownloadUrl;

    @Value("${app.storage.cookedfiles-dir}") String cookedS3Path;


    public String uploadToS3(MultipartFile file, String bucketName) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());

        if (!bucketExists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }

        String key = UUID.randomUUID() + "." + file.getOriginalFilename();

        try (InputStream stream = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(key)
                    .stream(stream, file.getSize(), -1L)
                    .contentType(file.getContentType())
                    .build());

            String presignedUrl = presignedDownloadUrl.makeUrl(key, bucketName);
            log.info("Uploaded {} (size: {}) to the bucket {}.\nReusable URL: {}.", key, file.getSize(), bucketName, presignedUrl);

            return presignedUrl;
        } catch (Exception e) {
            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
        }

    }




}