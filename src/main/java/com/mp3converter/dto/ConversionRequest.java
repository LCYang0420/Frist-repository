package com.mp3converter.dto;

import javax.validation.constraints.*;

public class ConversionRequest {
    @NotNull
    @NotBlank(message = "Filename is required")
    private String filename;

    @NotNull
    @Min(value = 128, message = "Bitrate must be at least 128 kbps")
    @Max(value = 320, message = "Bitrate cannot exceed 320 kbps")
    private int bitrate = 192;

    @NotNull
    @NotBlank(message = "File format is required")
    private String format;

    // Getters and Setters
    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public int getBitrate() {
        return bitrate;
    }

    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}