package com.eda.FileConverterApp.utils;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UUIDParser {

    public UUID parseUUID(String fullObjectKey) {
        int lastSlash = fullObjectKey.lastIndexOf('/');
//        String folderPrefix = (lastSlash != -1) ? fullObjectKey.substring(0, lastSlash + 1) : ""; // "path/to/the/file/"
        String fileName = (lastSlash != -1) ? fullObjectKey.substring(lastSlash + 1) : fullObjectKey; // "6a1f29ee-...sample.txt"


        int firstDot = fileName.indexOf('.');
        if (firstDot <= 0) {
            throw new IllegalArgumentException("Invalid filename format: " + fileName);
        }

        String uuidString = fileName.substring(0, firstDot);
//        String restOfFileName = fileName.substring(firstDot + 1); // "sample.txt"
        return UUID.fromString(uuidString);
    }
}
