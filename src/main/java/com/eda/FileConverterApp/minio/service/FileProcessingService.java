package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.model.InboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import com.eda.FileConverterApp.utils.PresignedDownloadUrl;
import io.minio.*;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessingService {

    private final MinioClient minioClient;
    private final PresignedDownloadUrl presignedDownloadUrl;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final InboxRepository inboxRepository;
    @Value("${app.storage.rawfiles-dir}") String rawS3Path;
    @Value("${app.storage.cookedfiles-dir}") String cookedS3Path;




//    public void downloadFromS3(String bucketName, String filename) throws Exception {
//        Path target = Path.of("/home/nomad/Downloads/FileConverterApp/src/main/resources/data/fromS3")
//                .resolve(filename);
//
//
//        minioClient.downloadObject(
//                DownloadObjectArgs.builder()
//                        .bucket(bucketName)
//                        .object(filename)
//                        .filename(target.toString())
//                        .build()
//        );
//    }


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
            System.out.printf("Uploaded %s (size: %s) to the bucket %s.\nURL: %s.", key, file.getSize(), bucketName, presignedUrl);

            return presignedUrl;
        } catch (Exception e) {
            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
        }

    }

    public void checkAndDownloadFromS3(String presignedUrl)
            throws Exception {

        URI uri = URI.create(presignedUrl);
        String rawFileName = Path.of(uri.getPath()).getFileName().toString(); // e.g., "uuid.sample.txt"

        int firstDot = rawFileName.indexOf('.');
        if (firstDot <= 0) {
            throw new IllegalArgumentException("Invalid filename format: " + rawFileName);
        }

        UUID fileUuid = UUID.fromString(rawFileName.substring(0, firstDot));
        System.out.println("* * * File uuid: * * *" + fileUuid);
        String restOfName = rawFileName.substring(firstDot + 1);

        // 1. Quit if already seen in db.inbox
        if (inboxRepository.existsById(fileUuid)) {
            System.out.printf("%s is already seen. Aborting.", fileUuid);
            return;
        }

        inboxRepository.save(new InboxRecord(fileUuid));
        System.out.println("New uuid added to inbox: " + fileUuid);

//        Path downloadedPath = downloadFromS3(uri, rawS3Path);
    }

    //    TODO: refactor
    private String downloadFromS3(URI uri)
            throws IOException, InterruptedException {
//        URI uri = URI.create(presignedUrl);
//        Path filename = Path.of(uri.getPath()).getFileName()
        HttpRequest request = HttpRequest.newBuilder()
//                .uri(URI.create(presignedUrl))
                .uri(uri)
                .GET()
                .build();

        HttpResponse<Path> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofFile(Path.of(rawS3Path)));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to download file. HTTP status: " + response.statusCode());
        }

        return rawS3Path;
    }
}