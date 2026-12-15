package com.eda.FileConverterApp.minio.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Slf4j
@Component
public class FileConversionService {

    @Value("${app.storage.cookedfiles-dir}")
    private Path cookedDir;

    public Path convertFile(Path path) {
        String fileName = path.getFileName().toString();
        int firstDot = fileName.indexOf('.');
        int secondDot = (firstDot != -1) ? fileName.indexOf('.', firstDot + 1) : -1;

        if (secondDot == -1) {
            throw new IllegalArgumentException("Filename does not contain a second dot: " + fileName);
        }

        String newFileName = fileName.substring(0, secondDot) + "_pdf" + fileName.substring(secondDot);
        Path targetPath = cookedDir.resolve(newFileName);

        try {
//            Files.createDirectories(cookedDir);
            Files.copy(path, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("{} is stored into {}.", newFileName, targetPath);
            return targetPath;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store file in " + cookedDir, e);
        }

    }
}
