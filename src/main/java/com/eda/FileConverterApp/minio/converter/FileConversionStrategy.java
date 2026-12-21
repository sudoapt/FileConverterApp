package com.eda.FileConverterApp.minio.converter;

import java.nio.file.Path;
import java.util.Set;

public interface FileConversionStrategy {
    // define supported extensions for a certain implementation
    Set<String> supportedExtensions();

    // make an actual conversion
    Path convert(Path rawFilePath);
}
