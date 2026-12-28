package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.exceptions.UnsupportedFileExtensionException;
import io.minio.DownloadObjectArgs;
import io.minio.MinioClient;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadingService {

    private final FileConversionService converter;
    private final MinioClient minioClient;

    @Value("${app.storage.rawfiles-dir}")
    String rawS3Path;




    public List<Path> processRawFile(URI uri, String rawFileName) throws UnsupportedFileExtensionException, MinioException, IOException {
        Path rawFile = fetchFromS3(uri, rawFileName);
        try{
            return converter.convertToPdf(rawFile);
        } finally {
            Files.deleteIfExists(rawFile);
        }
    }

    private Path fetchFromS3(URI uri, String filename) throws MinioException, IOException {
        // uri.getPath() -> "/fileconverter/11ceacc8-77f3-4f0b-ad04-5ce27ebbb673.txt"
        String[] parts = uri.getPath().substring(1).split("/", 2);
        String bucket = parts[0];
        String objectKey = parts[1];

        // Extract just the file name ("11ceacc8-77f3-4f0b-ad04-5ce27ebbb673.txt")
        String cleanFileName = Path.of(objectKey).getFileName().toString();

        Path targetDir = Path.of(rawS3Path);
        Files.createDirectories(targetDir); // Prevents NoSuchFileException if folder doesn't exist
        Path destinationFile = targetDir.resolve(cleanFileName);

        minioClient.downloadObject(
                DownloadObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .filename(destinationFile.toString())
                        .overwrite(true)
                        .build());

        return destinationFile;
    }

}