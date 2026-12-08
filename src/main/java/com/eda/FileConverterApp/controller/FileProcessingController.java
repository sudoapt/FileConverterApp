package com.eda.FileConverterApp.controller;

import com.eda.FileConverterApp.minio.FileProcessingService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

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
                            "/home/nomad/Downloads/FileConverterApp/src/main/resources/data/fromS3"
            ) String path) throws Exception {
        String destination = path + "/" + key;
        fileProcessingService.downloadFromS3(key, bucket, destination);

        return ResponseEntity.ok("Saved to " + destination);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadToS3(
            @RequestParam ("file")MultipartFile file,
            @RequestParam String bucket
    ) {
        try {
            String fileName = fileProcessingService.uploadToS3(file, bucket);
            return ResponseEntity.ok(Map.of(
                    "message", "File uploaded successfully",
                    "fileName", fileName
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
}


