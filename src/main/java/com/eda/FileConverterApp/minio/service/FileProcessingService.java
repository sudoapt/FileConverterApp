package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.utils.PresignedDownloadUrl;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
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


@Service
@RequiredArgsConstructor
public class FileProcessingService {

    private final MinioClient minioClient;
    private final PresignedDownloadUrl presignedDownloadUrl;
    private final HttpClient httpClient = HttpClient.newHttpClient();


    //    TODO: refactor
    public String downloadFromS3(String presignedUrl) throws IOException, InterruptedException {
        URI uri = URI.create(presignedUrl);

        Path filename = Path.of(uri.getPath()).getFileName();
        System.out.printf("* * * FILENAME: %s * * *", filename);
        Path target = Path.of("/home/nomad/Downloads/FileConverterApp/src/main/resources/data/fromS3")
                .resolve(filename);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(presignedUrl))
                .GET()
                .build();

        HttpResponse<Path> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofFile(target));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to download file. HTTP status: " + response.statusCode());
        }

//        return presignedUrl;
        return presignedUrl;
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

            String presignedUrl = presignedDownloadUrl.makeUrl(key, bucketName);
            System.out.printf("Uploaded %s (size: %s) to the bucket %s.\nURL: %s.", key, file.getSize(), bucketName, presignedUrl);

            return presignedUrl;
        } catch (Exception e) {
            throw  new RuntimeException("Failed to upload the file to the S3 storage: " + e);
        }

    }
}
