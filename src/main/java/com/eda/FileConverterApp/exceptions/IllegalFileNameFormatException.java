package com.eda.FileConverterApp.exceptions;

import com.eda.FileConverterApp.dto.IllegalFileNameFormatExtensionDto;
import lombok.Getter;

@Getter
public class IllegalFileNameFormatException extends RuntimeException {
    private final IllegalFileNameFormatExtensionDto exceptionDto;

    public IllegalFileNameFormatException( String filename) {
        String message = String.format("Illegal filename format. " +
                "Required format: uuid.filename.extension: either uuid or name is missing." +
                "Provided filename: %s", filename);
        super(message);
        this.exceptionDto = IllegalFileNameFormatExtensionDto.of(
                filename,
                "ILLEGAL_FILENAME_FORMAT",
                message
        );
    }
}
