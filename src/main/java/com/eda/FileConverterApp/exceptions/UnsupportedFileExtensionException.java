package com.eda.FileConverterApp.exceptions;

import com.eda.FileConverterApp.dto.UnsupportedExtensionDto;
import lombok.Getter;

@Getter
public class UnsupportedFileExtensionException extends RuntimeException {

    private final UnsupportedExtensionDto exceptionDto;

    // Constructor accepting a pre-built DTO
    public UnsupportedFileExtensionException(UnsupportedExtensionDto exceptionDto) {
        super(exceptionDto.message());
        this.exceptionDto = exceptionDto;
    }

    public UnsupportedFileExtensionException(String filename, String fileExtension){
        String message = String.format("Unsupported extension: %s. Allowed extensions are: %s",
                fileExtension, filename);
        super(message);
        this.exceptionDto = UnsupportedExtensionDto.of(
                filename,
                fileExtension,
                "UNSUPPORTED_FILE_EXTENSION",
                message);
    }

}
