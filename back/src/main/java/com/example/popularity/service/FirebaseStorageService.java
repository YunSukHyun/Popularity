package com.example.popularity.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    public UploadedFile uploadFile(MultipartFile file, String folder) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        String safeFilename = UUID.randomUUID() + "-" + originalFilename;
        String path = folder + "/" + safeFilename;

        Bucket bucket = StorageClient.getInstance().bucket();

        Blob blob = bucket.create(
                path,
                file.getInputStream(),
                file.getContentType()
        );

        String encodedPath = URLEncoder.encode(path, StandardCharsets.UTF_8);
        String downloadUrl = String.format(
                "https://firebasestorage.googleapis.com/v0/b/%s/o/%s?alt=media",
                bucket.getName(),
                encodedPath
        );

        return new UploadedFile(path, downloadUrl);
    }

    public void deleteFile(String path) {
        if (path == null || path.isBlank()) {
            return;
        }

        Bucket bucket = StorageClient.getInstance().bucket();
        Blob blob = bucket.get(path);

        if (blob != null) {
            blob.delete();
        }
    }

    public record UploadedFile(String path, String url) {}
}