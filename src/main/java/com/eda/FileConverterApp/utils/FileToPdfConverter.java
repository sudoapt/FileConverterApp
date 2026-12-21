package com.eda.FileConverterApp.utils;

import com.eda.FileConverterApp.minio.service.FileUploadingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
@Slf4j
@RequiredArgsConstructor
public class FileToPdfConverter {

    @Value("${app.storage.cookedfiles-dir}")
    private Path cookedDir;
    private final FileUploadingService fileUploadingService;

    public Path convertToPdf(Path filePath) {
        String fileName = filePath.getFileName().toString();
        int lastDotIndex = fileName.lastIndexOf('.');

        String baseName = (lastDotIndex > 0) ? fileName.substring(0, lastDotIndex) : fileName;
        String pdfFileName = baseName + ".pdf";

        Path targetPath = cookedDir.resolve(pdfFileName);

        try {
            Files.copy(filePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("{} is stored into {}.", pdfFileName, targetPath);
            return targetPath;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store file in " + cookedDir, e);
        }
    }
}
