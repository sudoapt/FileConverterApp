package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.UnsupportedExtensionDto;
import com.eda.FileConverterApp.exceptions.UnsupportedFileExtensionException;
import com.eda.FileConverterApp.minio.converter.FileConversionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class FileConversionService {

    private final Map<String, FileConversionStrategy> strategyMap;

    // Spring scans the entire application for every class implementing PdfConversionStrategy
    // and puts them all into a list
    public FileConversionService(List<FileConversionStrategy> strategyList){
        this.strategyMap = new HashMap<>();
        for (FileConversionStrategy strategy: strategyList) {
            for (String ext: strategy.supportedExtensions()) {
                this.strategyMap.put(ext.toLowerCase(), strategy); // png -> ImageToPdfStrategy etc
            }
        }
    }

    public List<Path> convertToPdf(Path file) throws IOException {
        FileInfo fileInfo = extractFileInfo(file);
        String filename = fileInfo.filename();
        String extension = fileInfo.extension();

        FileConversionStrategy strategy = strategyMap.get(extension.toLowerCase());
        if (strategy == null) {
            String message = String.format("Unsupported extension: %s. Allowed extensions are: %s",
                    extension, filename);
            UnsupportedExtensionDto dto = UnsupportedExtensionDto.of(
                    filename,
                    extension,
                    "UNSUPPORTED_FILE_EXTENSION",
                    message);
            throw new UnsupportedFileExtensionException(dto);

        }

        return strategy.convert(file);
    }

    public record FileInfo(String filename, String extension) {}

    private FileInfo extractFileInfo(Path file) {
        String name = file.getFileName().toString();
        int lastDot = name.lastIndexOf('.');

        if (lastDot == -1) {
            return new FileInfo(name, "");
        }

        String filename = name.substring(0, lastDot);
        String extension = name.substring(lastDot + 1);
        return new FileInfo(filename, extension);
    }


}
