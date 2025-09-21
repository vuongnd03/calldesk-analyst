package com.example.model.audio.fillteraudio.NoiseReduction;

import java.io.File;

import com.example.model.audio.fillteraudio.base.AudioFilterr;

public class NoiseReductionFilter extends AudioFilterr {
    @Override
    public File apply(File input, String outputFolder) throws Exception {
        return runFfmpeg(input, outputFolder, "denoise", "-af", "afftdn");
    }
}