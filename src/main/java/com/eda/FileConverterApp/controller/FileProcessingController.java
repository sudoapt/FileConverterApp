package com.eda.FileConverterApp.controller;

import com.eda.FileConverterApp.minio.service.FileProcessingManager;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@AllArgsConstructor
public class FileProcessingController {

    private final FileProcessingManager fileProcessingManager;

    @PostMapping("/convert")
    public ResponseEntity<String> fetchConvertAndUpload(
            @RequestParam String presignedUrl) throws Exception {

        UUID fileUuid = fileProcessingManager.convertingProcessPipeline(presignedUrl);

        return ResponseEntity.ok("Processed and queued file UUID: " + fileUuid);
    }

}


