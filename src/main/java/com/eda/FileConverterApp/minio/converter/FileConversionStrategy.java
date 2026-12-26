package com.eda.FileConverterApp.minio.converter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public interface FileConversionStrategy {

    Set<String> supportedExtensions();

    List<Path> convert(Path rawFilePath) throws IOException;
}
