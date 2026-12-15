package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.dto.CookedFileDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileProcessingManager {

    private final FileDownloadingService fileDownloadingService;
    private final FileUploadingService fileUploadingService;


    public UUID convertingProcessPipeline(String presignedUrl) throws Exception {
        CookedFileDto cookedFileDto = fileDownloadingService.checkAndDownloadFromS3(presignedUrl);
        if (cookedFileDto == null) {
            return null;
        }

        UUID fileUuid = cookedFileDto.fileUuid();
        fileUploadingService.uploadToS3AndQue(cookedFileDto);

        return fileUuid;
    }

}