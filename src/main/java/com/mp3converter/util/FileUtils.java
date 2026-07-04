package com.mp3converter.util;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileUtils {

    public static String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String uniqueId = UUID.randomUUID().toString();
        return uniqueId + (extension != null ? "." + extension : "");
    }

    public static String getFileExtension(String filename) {
        if (filename == null) {
            return null;
        }
        String fileName = new File(filename).getName();
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? null : fileName.substring(dotIndex + 1);
    }

    public static String getContentType(String filename) {
        if (filename == null) {
            return null;
        }
        try {
            return Files.probeContentType(Paths.get(filename));
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    public static boolean isAudioFile(String filename) {
        if (filename == null) {
            return false;
        }
        String extension = getFileExtension(filename).toLowerCase();
        return extension.equals("mp3") || extension.equals("wav") ||
               extension.equals("aac") || extension.equals("flac") ||
               extension.equals("ogg") || extension.equals("m4a") ||
               extension.equals("wma");
    }

    public static byte[] readFileToBytes(File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    public static void writeBytesToFile(byte[] bytes, File file) throws IOException {
        Path path = file.toPath();
        Files.createDirectories(path.getParent());
        Files.write(path, bytes);
    }
}