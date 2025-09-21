package com.example.model.ingestion.adapter;

import java.io.IOException;
//exception xử lý lỗi khi lấy file
public class ExceptionAdapter extends  IOException{
    public ExceptionAdapter(String message){
        super(message);
    }
    public ExceptionAdapter(String message, Throwable cause) {
        super(message, cause);
    }
}
