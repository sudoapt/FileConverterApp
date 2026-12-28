package com.eda.FileConverterApp.exceptions;

import com.eda.FileConverterApp.dto.UnsupportedExtensionDto;
import lombok.Getter;

@Getter
public class UnsupportedFileExtensionException extends RuntimeException {

    private final UnsupportedExtensionDto exceptionDto;


    public UnsupportedFileExtensionException(String fileUUID, String filename, String fileExtension){
        String message = String.format("Unsupported extension: %s. Allowed extensions are: %s",
                fileExtension, filename);
        super(message);
        this.exceptionDto = UnsupportedExtensionDto.of(
                fileUUID,
                filename,
                fileExtension,
                "UNSUPPORTED_FILE_EXTENSION",
                message);
    }

}
