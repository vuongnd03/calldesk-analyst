package com.example.model.ingestion;

import java.io.File;
import java.util.List;

import com.example.model.core.CallSession;

public abstract class AudioSource {
    public abstract List<File> fetchAudioFiles(); 
    public abstract CallSession createSession(); 
}
