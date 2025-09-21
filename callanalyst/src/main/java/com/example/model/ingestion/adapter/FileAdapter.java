package com.example.model.ingestion.adapter;

import java.io.File;

public class FileAdapter {
    private final String filepath;

    public FileAdapter(String filepath){
        this.filepath = filepath;
    }
    public File getFile(){
        return new File(filepath);
    }
}
