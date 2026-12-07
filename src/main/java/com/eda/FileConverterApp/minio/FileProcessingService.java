package com.eda.FileConverterApp.minio;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;


@Service
@AllArgsConstructor
public class FileProcessingService {

    private final  FileStorageService fileStorageService;

    public void saveToLocalStorage( String key, String bucketName, String localPath) throws Exception {
        Path target = Path.of(localPath);

        try (InputStream stream = fileStorageService.downloadFromS3(key, bucketName)) {
            Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
