package com.eda.FileConverterApp.minio;

import io.minio.*;
import io.minio.errors.MinioException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
@AllArgsConstructor
public class FileProcessingService {

    public final MinioClient minioClient;

//    TODO: refactor
    public Path downloadFromS3(String key, String bucketName, String localPath) throws MinioException, IOException {
        Path target = Path.of(localPath);
//        if (target.getParent() != null) {
//            Files.createDirectories(target.getParent());
//        }
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                .object(key)
                .bucket(bucketName)
                .build())) {
            Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
        }

        return target;
    }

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

            System.out.printf("Uploaded %s (size: %s) to the bucket %s", key, file.getSize(), bucketName);

            return key;
        } catch (Exception e) {
            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
        }

    }
}
