package com.eda.FileConverterApp.dto;

import java.nio.file.Path;
import java.util.UUID;

public record CookedFileDto(UUID fileUuid, Path filePath) {
}
