package com.duong.LMS.shared.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3Service {
    private final S3Client s3Client;

    @Value("${aws.bucket.name}")
    private String bucketName;

    @Value("${cloud.aws.region.static}")
    private String region;

    /**
     * Upload a file to S3
     * @param file The file to upload
     * @return The S3 object URL
     * @throws RuntimeException if upload fails
     */
    public String uploadFile(String uniqueKey, MultipartFile file) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(uniqueKey)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putObjectRequest,
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            return getObjectUrl(uniqueKey);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to S3", e);
        } catch (S3Exception e) {
            throw new RuntimeException("S3 error during file upload: " + e.getMessage(), e);
        }
    }

    public String generateUniqueKey(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * Upload a file to S3 with byte array
     * @param key The S3 object key (file path/name)
     * @param fileContent The file content as byte array
     * @param contentType The MIME type of the file
     * @return The S3 object URL
     * @throws RuntimeException if upload fails
     */
    public String uploadFile(String key, byte[] fileContent, String contentType) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .contentLength((long) fileContent.length)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileContent));

            return getObjectUrl(key);
        } catch (S3Exception e) {
            throw new RuntimeException("S3 error during file upload: " + e.getMessage(), e);
        }
    }

    /**
     * Generate a pre-signed URL for downloading a file from S3
     * @param key The S3 object key
     * @param expiration Expiration time in minutes
     * @return Pre-signed URL as string
     */
    public String getSignedUrl(String key, int expiration) {
        try (S3Presigner presigner = S3Presigner.builder().region(Region.of(region)).build()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expiration))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(presignRequest);
            return presignedRequest.url().toString();
        } catch (S3Exception e) {
            throw new RuntimeException("Failed to generate signed URL: " + e.getMessage(), e);
        }
    }

    /**
     * Generate a pre-signed URL for uploading a file to S3
     * @param key The S3 object key
     * @param contentType The MIME type of the file to be uploaded
     * @param expiration Expiration time in minutes
     * @return Pre-signed URL as string
     */
    public String getSignedUploadUrl(String key, String contentType, int expiration) {
        try (S3Presigner presigner = S3Presigner.create()) {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expiration))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presignedRequest = presigner.presignPutObject(presignRequest);
            return presignedRequest.url().toString();
        } catch (S3Exception e) {
            throw new RuntimeException("Failed to generate signed upload URL: " + e.getMessage(), e);
        }
    }

    /**
     * Check if an object exists in S3
     * @param key The S3 object key
     * @return true if object exists, false otherwise
     */
    public boolean objectExists(String key) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.headObject(headObjectRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            throw new RuntimeException("Error checking object existence: " + e.getMessage(), e);
        }
    }

    /**
     * Delete an object from S3
     * @param key The S3 object key
     */
    public void deleteObject(String key) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
        } catch (S3Exception e) {
            throw new RuntimeException("Failed to delete object: " + e.getMessage(), e);
        }
    }

    /**
     * Get the public URL of an S3 object
     * @param key The S3 object key
     * @return The public URL
     */
    private String getObjectUrl(String key) {
        return String.format("https://%s.s3.amazonaws.com/%s", bucketName, key);
    }
}
