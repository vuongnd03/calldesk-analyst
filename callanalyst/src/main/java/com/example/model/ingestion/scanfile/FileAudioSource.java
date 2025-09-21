package com.example.model.ingestion.scanfile;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.example.model.core.CallSession;
import com.example.model.ingestion.AudioSource;

// quét file từ thư mục
public class FileAudioSource extends AudioSource {
    private final File directory;

    public FileAudioSource(String folderPath) {
        this.directory = new File(folderPath);
    }

    @Override
    public List<File> fetchAudioFiles() {
        List<File> files = new ArrayList<>();
        if (directory.exists() && directory.isDirectory()) {
            File[] directoryFiles = directory.listFiles();
            if (directoryFiles != null) {
                Arrays.stream(directoryFiles)
                        .filter(f -> {
                            String name = f.getName().toLowerCase();
                            return name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".ogg");
                        })
                        .forEach(files::add);
            }
        }
        return files;
    }
    @Override
    public CallSession createSession(){
        return null;
    }

}
