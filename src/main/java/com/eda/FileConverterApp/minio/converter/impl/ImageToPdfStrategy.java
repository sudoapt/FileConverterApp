package com.eda.FileConverterApp.minio.converter.impl;

import com.eda.FileConverterApp.minio.converter.FileConversionStrategy;
import com.eda.FileConverterApp.minio.service.FileConversionService;
import com.eda.FileConverterApp.utils.FileToPdfConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ImageToPdfStrategy implements FileConversionStrategy {
    private final FileToPdfConverter fileToPdfConverter;
    @Override
    public Set<String> supportedExtensions() {
        return Set.of("png", "jpg");
    }

    @Override
    public Path convert(Path rawFilePath) {
        return fileToPdfConverter.convertToPdf(rawFilePath);
    }
}
