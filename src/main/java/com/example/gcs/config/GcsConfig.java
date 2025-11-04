package com.example.gcs.config;

import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class GcsConfig {

    @Value("${app.gcs.credentials-file:}")
    private String credentialsFile;

    @Value("${app.gcs.project-id:}")
    private String projectId;

    @Bean
    public Storage storage() throws IOException {
        if (credentialsFile != null && !credentialsFile.isBlank() && Files.exists(Path.of(credentialsFile))) {
            FileInputStream fis = new FileInputStream(credentialsFile);
            ServiceAccountCredentials creds = ServiceAccountCredentials.fromStream(fis);
            return StorageOptions.newBuilder()
                    .setCredentials(creds)
                    .setProjectId(projectId)
                    .build()
                    .getService();
        } else {
            // Fall back to ADC / environment variable GOOGLE_APPLICATION_CREDENTIALS
            return StorageOptions.getDefaultInstance().getService();
        }
    }
}
