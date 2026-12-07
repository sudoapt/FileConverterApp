package com.eda.FileConverterApp.controller;

import com.eda.FileConverterApp.minio.FileProcessingService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
@AllArgsConstructor
public class FileProcessingController {
    private final FileProcessingService fileProcessingService;

    @PostMapping("/fetch")
    public ResponseEntity<String> fetchToDisk(
            @RequestParam String bucket,
            @RequestParam String key,
            @RequestParam(
                    defaultValue =
                            "/home/nomad/Downloads/FileConverterApp/src/main/resources/data/outcoming"
            ) String path) throws Exception {
        String destination = path + "/" + key;
        fileProcessingService.saveToLocalStorage(key, bucket, destination);

        return ResponseEntity.ok("Saved to " + destination);
    }
}


