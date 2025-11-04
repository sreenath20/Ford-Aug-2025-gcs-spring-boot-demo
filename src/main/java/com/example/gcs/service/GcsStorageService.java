package com.example.gcs.service;

//import com.google.cloud.Page;
import com.google.api.gax.paging.Page;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.SignUrlOption;
import com.google.cloud.storage.Storage.BlobListOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class GcsStorageService {

    private final Storage storage;
    private final String bucketName;

    public GcsStorageService(Storage storage,
                             @Value("${app.gcs.bucket}") String bucketName) {
        this.storage = storage;
        this.bucketName = bucketName;
    }

    public String upload(MultipartFile file, String objectName) throws IOException {
        BlobId blobId = BlobId.of(bucketName, objectName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();
        storage.create(blobInfo, file.getInputStream());
        return objectName;
    }

    public byte[] download(String objectName) {
        Blob blob = storage.get(BlobId.of(bucketName, objectName));
        if (blob == null) return null;
        return blob.getContent();
    }

    public List<String> listObjects() {
        List<String> names = new ArrayList<>();
        Page<Blob> blobs = storage.list(bucketName, BlobListOption.pageSize(100));
        for (Blob b : blobs.iterateAll()) {
            names.add(b.getName());
        }
        return names;
    }

    public boolean delete(String objectName) {
        return storage.delete(BlobId.of(bucketName, objectName));
    }

    public URL generateSignedUrl(String objectName, int durationMinutes) {
        BlobInfo blobInfo = BlobInfo.newBuilder(BlobId.of(bucketName, objectName)).build();
        URL signedUrl = storage.signUrl(blobInfo, durationMinutes, TimeUnit.MINUTES, SignUrlOption.withV4Signature());
        return signedUrl;
    }
}
