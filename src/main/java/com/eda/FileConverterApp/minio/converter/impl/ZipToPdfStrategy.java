package com.eda.FileConverterApp.minio.converter.impl;

import com.eda.FileConverterApp.minio.converter.FileConversionStrategy;
import com.eda.FileConverterApp.utils.FileToPdfConverter;
import com.eda.FileConverterApp.utils.Unzipper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ZipToPdfStrategy implements FileConversionStrategy {
    private final FileToPdfConverter fileToPdfConverter;
    @Value("${app.storage.rawfiles-temp-dir}")
    Path tempDir;

    @Override
    public Set<String> supportedExtensions() {
        return Set.of("zip");
    }

    @Override
    public List<Path> convert(Path rawFilePath) throws IOException {

        Path jobTempDir = null;
        try {
            Files.createDirectories(tempDir);
            jobTempDir = Files.createTempDirectory(tempDir, "unzip");

            List<Path> unzipped = Unzipper.unzip(rawFilePath, jobTempDir);

            return unzipped.stream()
                    .map(fileToPdfConverter::convertToPdf)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to unzip file: " + rawFilePath, e);
        } finally {
            if (jobTempDir != null) {
                FileSystemUtils.deleteRecursively(jobTempDir);
            }
        }
    }
}
