package com.eda.FileConverterApp.utils;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class Unzipper {

    public static List<Path> unzip(Path zipPath, Path targetDir) throws IOException {
        Files.createDirectories(targetDir);
        Path normalizedTargetDir = targetDir.toAbsolutePath().normalize();
        List<Path> unzippedFiles = new ArrayList<>();

        try (InputStream fileInputStream = Files.newInputStream(zipPath)) {
            ZipInputStream zipInputStream = new ZipInputStream(fileInputStream);

            ZipEntry zipEntry;
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                String zipEntryName = zipEntry.getName();
                // flatten out .zip
                String flatFileName = Path.of(zipEntryName).getFileName().toString();
                Path resolvedPath = normalizedTargetDir.resolve(flatFileName).normalize();

                // zip slip vulnerability
                if (!resolvedPath.startsWith(normalizedTargetDir)) {
                    throw new IOException("Zip entry outside target directory: " + zipEntry.getName());
                }


                if (zipEntry.isDirectory()) {
                    Files.createDirectories(resolvedPath);
                } else {
                    Files.createDirectories(resolvedPath.getParent()); // handle all the inner dirs
                    Files.copy(zipInputStream, resolvedPath, StandardCopyOption.REPLACE_EXISTING);
                    unzippedFiles.add(resolvedPath);
                }
                zipInputStream.closeEntry();
            }
        }

        return unzippedFiles;

    }
}

