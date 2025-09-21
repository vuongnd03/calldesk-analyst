package com.example.model.audio.fillteraudio.base;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public abstract class AudioFilterr {    
    //Mỗi filter con phải triển khai apply()
    public abstract File apply(File input, String outputFolder) throws Exception;
    
    //Tiện ích cắt đuôi file (dùng chung)
     
    protected String stripExtension(String name) {
        int idx = name.lastIndexOf(".");
        return (idx == -1) ? name : name.substring(0, idx);
    }
    //chạy ffmpeg (dùng chung)
    protected File runFfmpeg(File input, String outputFolder, String suffix, String... args)
            throws IOException, InterruptedException {

        // Validate input parameters
        if (input == null || !input.exists()) {
            throw new IllegalArgumentException("Input file does not exist: " + input);
        }
        
        if (outputFolder == null || outputFolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Output folder cannot be null or empty");
        }
        // Ensure output folder exists
        File outputDir = new File(outputFolder);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        String outputPath = outputFolder + "/" + stripExtension(input.getName()) + "_" + suffix + ".wav";

        ProcessBuilder pb = new ProcessBuilder();
        pb.command().add("ffmpeg");
        pb.command().add("-y"); // Overwrite output files
        pb.command().add("-i");
        pb.command().add(input.getAbsolutePath());
        pb.command().addAll(Arrays.asList(args));
        pb.command().add(outputPath);
        pb.inheritIO();
        
        Process p = pb.start();
        int exitCode = p.waitFor();
        if (exitCode != 0) {
            throw new IOException("FFmpeg failed with exit code " + exitCode + 
                                " for input: " + input.getAbsolutePath());
        }

        File outputFile = new File(outputPath);
        if (!outputFile.exists()) {
            throw new IOException("Output file was not created: " + outputPath);
        }

        return outputFile;
    }
}


