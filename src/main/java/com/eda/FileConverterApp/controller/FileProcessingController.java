package com.eda.FileConverterApp.controller;

import com.eda.FileConverterApp.minio.service.FileDownloadingService;
import com.eda.FileConverterApp.minio.service.FileUploadingService;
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
    private final FileUploadingService fileUploadingService;
    private final FileDownloadingService fileDownloadingService;

    @PostMapping("/fetch")
    public ResponseEntity<String> fetchToDisk(
            @RequestParam String presignedUrl,
            @RequestParam(
                    defaultValue =
                            "/home/nomad/Downloads/FileConverterApp/src/main/resources/data/fromS3"
            ) String path) throws Exception {

        fileDownloadingService.downloadFromS3(presignedUrl);

        return ResponseEntity.ok("Saved to " + path);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadToS3(
            @RequestParam ("file")MultipartFile file,
            @RequestParam (value = "bucketName", defaultValue = "fileconverter") String bucketName
    ) {
        try {
            String presignedUrl = fileUploadingService.uploadToS3AndPublish(file, bucketName);
            return ResponseEntity.ok(Map.of(
                    "message", "File uploaded successfully",
                    "url", presignedUrl
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
}


