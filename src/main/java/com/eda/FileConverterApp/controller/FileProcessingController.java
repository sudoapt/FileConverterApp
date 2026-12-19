package com.eda.FileConverterApp.controller;

import com.eda.FileConverterApp.minio.service.FileProcessingManager;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@AllArgsConstructor
public class FileProcessingController {

    private final FileProcessingManager fileProcessingManager;
//
//    @PostMapping("/convert")
//    public ResponseEntity<String> fetchConvertAndUpload(
//            @RequestParam String presignedUrl) throws Exception {
//
//        UUID fileUuid = fileProcessingManager.convertingProcessPipeline(presignedUrl);
//
//        return ResponseEntity.ok("Processed and queued file UUID: " + fileUuid);
//    }

}


