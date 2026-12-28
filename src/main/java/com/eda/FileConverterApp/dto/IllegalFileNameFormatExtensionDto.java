package com.eda.FileConverterApp.dto;

import java.time.Instant;

public record IllegalFileNameFormatExtensionDto(
        String filename,
        String errorCode,
        String message,
        Instant timestamp
) {
    public static IllegalFileNameFormatExtensionDto of(String filename, String errorCode, String message){
        return new IllegalFileNameFormatExtensionDto(filename, errorCode, message, Instant.now());
    }
}
