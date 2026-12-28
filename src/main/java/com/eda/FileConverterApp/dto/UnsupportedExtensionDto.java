package com.eda.FileConverterApp.dto;

import java.time.Instant;

public record UnsupportedExtensionDto(
        String fileUUID,
        String filename,
        String fileExtension,
        String errorCode,
        String message,
        Instant timestamp
        ) {
    public static UnsupportedExtensionDto of(String fileUUID,String filename, String fileExtension, String errorCode, String message) {
        return new UnsupportedExtensionDto(fileUUID, filename, fileExtension, errorCode, message, Instant.now());
    }
}
