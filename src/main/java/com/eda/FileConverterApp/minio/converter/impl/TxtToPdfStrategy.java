package com.eda.FileConverterApp.minio.converter.impl;

import com.eda.FileConverterApp.minio.converter.FileConversionStrategy;
import com.eda.FileConverterApp.utils.FileToPdfConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TxtToPdfStrategy implements FileConversionStrategy {
    private final FileToPdfConverter fileToPdfConverter;
    @Override
    public Set<String> supportedExtensions() {
        return Set.of("txt");
    }

    @Override
    public List<Path> convert(Path rawFilePath) {
      return List.of(fileToPdfConverter.convertToPdf(rawFilePath));
    }
}
