package com.mp3converter.controller;

import com.mp3converter.dto.ApiResponse;
import com.mp3converter.dto.ConversionRequest;
import com.mp3converter.service.AudioConversionService;
import com.mp3converter.service.FileStorageService;
import com.mp3converter.util.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://127.0.0.1:3000"})
public class AudioConverterController {

    @Autowired
    private AudioConversionService audioConversionService;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<String>> uploadFile(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Please select a file to upload"));
            }

            String originalFilename = file.getOriginalFilename();
            if (!FileUtils.isAudioFile(originalFilename)) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Unsupported file format. Please upload an audio file."));
            }

            // Store the file
            String filePath = fileStorageService.storeFile(file, "upload");

            return ResponseEntity.ok(
                ApiResponse.success("File uploaded successfully", filePath)
            );

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to upload file", e.getMessage()));
        }
    }

    @PostMapping("/convert")
    public ResponseEntity<ApiResponse<byte[]>> convertToMp3(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "192") int bitrate) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Please select a file to convert"));
            }

            String originalFilename = file.getOriginalFilename();
            String format = FileUtils.getFileExtension(originalFilename).toLowerCase();

            // Check if file is already MP3
            if (format.equals("mp3")) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File is already in MP3 format"));
            }

            // Convert to MP3
            byte[] mp3Data = audioConversionService.convertToMp3(
                file.getBytes(), format, bitrate);

            return ResponseEntity.ok(
                ApiResponse.success("File converted successfully", mp3Data)
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to convert file", e.getMessage()));
        }
    }

    @PostMapping("/convert-batch")
    public ResponseEntity<ApiResponse<Map<String, String>>> convertBatch(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(defaultValue = "192") int bitrate) {

        try {
            Map<String, String> results = new HashMap<>();

            for (MultipartFile file : files) {
                try {
                    String originalFilename = file.getOriginalFilename();
                    String format = FileUtils.getFileExtension(originalFilename).toLowerCase();

                    if (!FileUtils.isAudioFile(originalFilename)) {
                        results.put(originalFilename, "Unsupported format");
                        continue;
                    }

                    if (format.equals("mp3")) {
                        results.put(originalFilename, "Already MP3");
                        continue;
                    }

                    byte[] mp3Data = audioConversionService.convertToMp3(
                        file.getBytes(), format, bitrate);

                    // Save converted file
                    String outputFilename = originalFilename.replaceFirst("[.][^.]+$", "") + ".mp3";
                    String outputPath = fileStorageService.storeFile(
                        new ByteArrayResource(mp3Data).getInputStream(), "converted");

                    results.put(originalFilename, "Success: " + outputFilename);

                } catch (Exception e) {
                    results.put(file.getOriginalFilename(), "Error: " + e.getMessage());
                }
            }

            return ResponseEntity.ok(
                ApiResponse.success("Batch conversion completed", results)
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Batch conversion failed", e.getMessage()));
        }
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(fileStorageService.getUploadDir()).resolve(filename);
            Resource resource = new ByteArrayResource(Files.readAllBytes(filePath));

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus() {
        Map<String, Object> status = new HashMap<>();

        // Check FFmpeg availability
        status.put("ffmpegAvailable", audioConversionService.isFFmpegAvailable());
        status.put("ffmpegVersion", audioConversionService.getFFmpegVersion());

        // Upload directory info
        File uploadDir = new File(fileStorageService.getUploadDir());
        status.put("uploadDirExists", uploadDir.exists());
        status.put("uploadDirPath", uploadDir.getAbsolutePath());
        status.put("uploadDirFreeSpace", uploadDir.getFreeSpace());

        return ResponseEntity.ok(
            ApiResponse.success("Status retrieved successfully", status)
        );
    }

    @DeleteMapping("/file/{filename}")
    public ResponseEntity<ApiResponse<String>> deleteFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(fileStorageService.getUploadDir()).resolve(filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return ResponseEntity.ok(
                    ApiResponse.success("File deleted successfully")
                );
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to delete file", e.getMessage()));
        }
    }

    @GetMapping("/supported-formats")
    public ResponseEntity<ApiResponse<String[]>> getSupportedFormats() {
        String[] formats = {"mp3", "wav", "aac", "flac", "ogg", "m4a", "wma"};
        return ResponseEntity.ok(
            ApiResponse.success("Supported formats retrieved", formats)
        );
    }
}