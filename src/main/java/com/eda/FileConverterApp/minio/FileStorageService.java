package com.eda.FileConverterApp.minio;

import io.minio.*;
import io.minio.errors.MinioException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;


@AllArgsConstructor
@Service
public class FileStorageService {


   private final MinioClient minioClient;


   private void uploadToS3(MultipartFile file, String key, String bucketName) throws Exception {

      boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
      if (!bucketExists) {
         minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
      }

      PutObjectArgs.builder()
              .bucket(bucketName)
              .object(key)
              .stream(file.getInputStream(), file.getSize(), -1L)
              .contentType(file.getContentType())
              .contentType(file.getOriginalFilename())
              .build();

      System.out.printf("Uploaded %s (size: %s) to bucket %s", file.getOriginalFilename(), file.getSize(), bucketName);
   }

   public InputStream downloadFromS3(String key, String bucketName)  throws MinioException {
      return minioClient.getObject(
              GetObjectArgs.builder()
                      .bucket(bucketName)
                      .object(key)
                      .build()
      );
   }

}
