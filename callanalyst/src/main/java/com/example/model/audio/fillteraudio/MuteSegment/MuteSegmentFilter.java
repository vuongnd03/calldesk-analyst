
package com.example.model.audio.fillteraudio.MuteSegment;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

import com.example.model.audio.fillteraudio.base.AudioFilterr;
// Simple silence detection without external VAD library
public class MuteSegmentFilter extends AudioFilterr {

    @Override
    public File apply(File input, String outputFolder) throws Exception {
        processWithVad(input);
        return input; // tạm thời trả về file gốc, bạn có thể chỉnh để ghi file mới
    }

    private void processWithVad(File audioFile) throws UnsupportedAudioFileException, IOException {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(audioFile)) {
            AudioFormat format = stream.getFormat();

            if (format.getSampleRate() != 16000 || format.getChannels() != 1) {
                throw new IllegalArgumentException("Cần WAV 16kHz, mono, PCM16");
            }

            // Simple silence detection based on amplitude threshold
            double silenceThreshold = 0.01; // Adjust this value as needed
            int frameSizeMs = 30; // 30ms frame
            int bytesPerFrame = (int) (format.getSampleRate() * frameSizeMs / 1000 * 2);

            byte[] buffer = new byte[bytesPerFrame];
            int bytesRead;
            int frameIndex = 0;

            while ((bytesRead = stream.read(buffer)) != -1) {
                if (bytesRead < buffer.length) break;

                boolean speech = isSpeechDetected(buffer, silenceThreshold);
                frameIndex++;

                if (speech) {
                    System.out.println("Frame " + frameIndex + ": CÓ GIỌNG NÓI");
                } else {
                    System.out.println("Frame " + frameIndex + ": IM LẶNG → bỏ qua");
                }
            }
        }
    }

    private boolean isSpeechDetected(byte[] audioData, double threshold) {
        // Calculate RMS (Root Mean Square) amplitude
        long sum = 0;
        for (byte b : audioData) {
            sum += b * b;
        }
        double rms = Math.sqrt((double) sum / audioData.length) / 128.0; // Normalize to 0-1
        return rms > threshold;
    }
}
