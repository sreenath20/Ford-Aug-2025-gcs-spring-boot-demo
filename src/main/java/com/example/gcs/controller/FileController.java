package com.example.gcs.controller;

import com.example.gcs.service.GcsStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final GcsStorageService gcsService;

    public FileController(GcsStorageService gcsService) {
        this.gcsService = gcsService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        String objectName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        gcsService.upload(file, objectName);
        return ResponseEntity.ok(objectName);
    }

    @GetMapping("/download/{name}")
    public ResponseEntity<byte[]> download(@PathVariable("name") String name) {
        byte[] data = gcsService.download(name);
        if (data == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/list")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(gcsService.listObjects());
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<?> delete(@PathVariable String name) {
        boolean removed = gcsService.delete(name);
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/signed-url/{name}")
    public ResponseEntity<String> signedUrl(@PathVariable String name) {
        return ResponseEntity.ok(gcsService.generateSignedUrl(name, 15).toString());
    }
}
