package com.example.model.audio.fillteraudio.Normalize;

import java.io.File;

import com.example.model.audio.fillteraudio.base.AudioFilterr;

public class NormalizeFilter extends AudioFilterr {
    @Override
    public File apply(File input, String outputFolder) throws Exception {
        // Use loudnorm filter for audio normalization
        // loudnorm: EBU R128 loudness normalization
        return runFfmpeg(input, outputFolder, "normalized", "-af", "loudnorm");
    }
}