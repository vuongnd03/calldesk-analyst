package com.example.model.ingestion.validate;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class FileValidator {

    public static boolean isValidAudio(File file) {
        String name = file.getName().toLowerCase();

        // Kiểm tra định dạng file trước
        if (!(name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".ogg"))) {
            return false;
        }

        // Kiểm tra header cơ bản (magic number)
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[4];
            if (fis.read(header) != 4) return false;

            // WAV
            if (name.endsWith(".wav") && header[0]=='R' && header[1]=='I' && header[2]=='F' && header[3]=='F')
                return true;

            // MP3
            if (name.endsWith(".mp3") && 
               ((header[0]=='I' && header[1]=='D' && header[2]=='3') || (header[0] & 0xFF) == 0xFF))
                return true;

            // OGG
            if (name.endsWith(".ogg") && header[0]=='O' && header[1]=='g' && header[2]=='g' && header[3]=='S')
                return true;

        } catch (IOException e) {
            return false;
        }

        return false;
    }
}
