package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.minio.converter.FileConversionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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

    public Path convertToPdf(Path file) {
        String extension = extractExtension(file);

        FileConversionStrategy strategy = strategyMap.get(extension.toLowerCase());
        if (strategy == null) {
            throw new UnsupportedOperationException("Unsupported extension: " + extension);
        }

        return strategy.convert(file);
    }

    private String extractExtension(Path file) {
        String name = file.getFileName().toString();
        int lastDot = name.lastIndexOf('.');
        return (lastDot == -1) ? "" : name.substring(lastDot + 1);
    }


}
