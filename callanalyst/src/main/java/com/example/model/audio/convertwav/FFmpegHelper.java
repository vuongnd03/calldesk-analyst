package com.example.model.audio.convertwav;

import java.io.File;
import java.io.IOException;
public class FFmpegHelper {

    //chuẩn hoá đưa về dạng audio wav
    public static File normalizeAudio(File input, String outputFolder) throws IOException, InterruptedException {
        File outDir = new File(outputFolder);
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        String outputPath = outputFolder + "/" + stripExtension(input.getName()) + "_normalized.wav";
        File outputFile = new File(outputPath);
        
        Process process = new ProcessBuilder(
                "ffmpeg",
                "-y",                  // overwrite nếu file tồn tại
                "-i", input.getAbsolutePath(),  // input
                "-ac", "1",            // 1 channel = mono
                "-ar", "16000",        // sample rate = 16kHz
                "-acodec", "pcm_s16le",// PCM 16-bit WAV
                outputFile.getAbsolutePath()
        ).inheritIO().start();

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("FFmpeg failed with exit code " + exitCode);
        }

        return outputFile;
    }

    private static String stripExtension(String name) {
        int idx = name.lastIndexOf(".");
        return (idx == -1) ? name : name.substring(0, idx);
    }
}
