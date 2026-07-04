package com.mp3converter.service;

import org.bytedeco.ffmpeg.global.ffmpeg;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class AudioConversionService {

    @Value("${ffmpeg.path}")
    private String ffmpegPath;

    public byte[] convertToMp3(byte[] audioData, String originalFormat, int bitrate) throws Exception {
        // Create temporary files
        Path inputPath = Files.createTempFile("input", "." + originalFormat);
        Path outputPath = Files.createTempFile("output", ".mp3");

        // Write input data to temporary file
        Files.write(inputPath, audioData);

        try {
            // Convert using FFmpeg
            convertWithFFmpeg(inputPath.toString(), outputPath.toString(), bitrate);

            // Read the converted MP3
            byte[] mp3Data = Files.readAllBytes(outputPath);

            return mp3Data;
        } finally {
            // Clean up temporary files
            Files.deleteIfExists(inputPath);
            Files.deleteIfExists(outputPath);
        }
    }

    private void convertWithFFmpeg(String inputFile, String outputFile, int bitrate) throws Exception {
        FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(inputFile);
        grabber.start();

        FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(outputFile, grabber.getAudioChannels());
        recorder.setSampleRate(grabber.getSampleRate());
        recorder.setAudioCodec(avcodec.AV_CODEC_ID_MP3);
        recorder.setAudioBitRate(bitrate * 1000);
        recorder.setFormat("mp3");
        recorder.start();

        Frame frame;
        while ((frame = grabber.grab()) != null) {
            recorder.record(frame);
        }

        recorder.stop();
        grabber.stop();
    }

    public byte[] convertToMp3JavaSound(byte[] audioData, AudioFormat sourceFormat, int bitrate) throws Exception {
        // Target MP3 format (using a simple PCM-based approach)
        AudioFormat targetFormat = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED,
            44100, // Sample rate
            16,    // Sample size in bits
            sourceFormat.getChannels(),
            sourceFormat.getChannels() * 2,
            44100,
            false
        );

        // Create input stream from byte array
        ByteArrayInputStream bais = new ByteArrayInputStream(audioData);
        AudioInputStream sourceStream = new AudioInputStream(bais, sourceFormat, audioData.length / sourceFormat.getFrameSize());

        // Create output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // AudioSystem doesn't directly support MP3 encoding, so we'll output WAV
        // In a real implementation, you would use a proper MP3 encoder
        AudioSystem.write(sourceStream, AudioFileFormat.Type.WAVE, baos);

        return baos.toByteArray();
    }

    public boolean isFFmpegAvailable() {
        try {
            return new File(ffmpegPath).exists();
        } catch (Exception e) {
            return false;
        }
    }

    public String getFFmpegVersion() {
        try {
            FFmpegFrameGrabber grabber = new FFmpegFrameGrabber("dummy");
            String version = grabber.getFormat();
            grabber.close();
            return version;
        } catch (Exception e) {
            return "Not available";
        }
    }
}