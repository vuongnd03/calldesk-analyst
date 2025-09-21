package com.example;

import com.example.controller.CallController;
import com.example.service.CallService;

public class App {
    public static void main(String[] args) throws InterruptedException {
        try {
            CallService callService = new CallService();
            CallController controller = new CallController(callService);

            // B1: nạp file vào queue
            String folderPath = "D:/audio"; // thư mục chứa file gốc
            controller.ingestFolder(folderPath, "0123456789", "0987654321");

            Thread.sleep(2000); // cho threadpool ingest xong

            // B2: xử lý filter 
            controller.processAll();

            // B3: xử lý preview (tự động duyệt tất cả file trong D:/filtered)
            controller.previewAll();

            // B4: shutdown service
            controller.shutdownService();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
