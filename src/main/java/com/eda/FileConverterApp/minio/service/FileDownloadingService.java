package com.eda.FileConverterApp.minio.service;

import com.eda.FileConverterApp.model.InboxRecord;
import com.eda.FileConverterApp.repository.InboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadingService {

    private final InboxRepository inboxRepository;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${app.storage.rawfiles-dir}") String rawS3Path;

    @Transactional
    public void checkAndDownloadFromS3(String presignedUrl)
            throws Exception {

        URI uri = URI.create(presignedUrl);
        String rawFileName = Path.of(uri.getPath()).getFileName().toString();

        int firstDot = rawFileName.indexOf('.');
        if (firstDot <= 0) {
            throw new IllegalArgumentException("Invalid filename format: " + rawFileName);
        }

        UUID fileUuid = UUID.fromString(rawFileName.substring(0, firstDot));

        if (inboxRepository.existsById(fileUuid)) {
            log.info("{} is already seen. Aborting downloading.", fileUuid);
            return;
        }

        fetchFromS3(uri, rawFileName);

        inboxRepository.save(new InboxRecord(fileUuid));
        log.info("New uuid added to inbox: {}", fileUuid);

    }

    private void fetchFromS3(URI uri, String filename) throws IOException, InterruptedException {
        Path destinationFile = Path.of(rawS3Path).resolve(filename);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<Path> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofFile(destinationFile));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to download file. HTTP status: " + response.statusCode());
        }
    }


}