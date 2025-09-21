package com.example.model.ingestion.adapter;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.example.model.core.CallSession;
import com.example.model.core.CallSessionState;
import com.example.model.ingestion.validate.FileValidator;

public class IngestionServiceThreadpool {
    private final ExecutorService executor = Executors.newFixedThreadPool(10);
    private final AudioQueue audioQueue = new AudioQueue();

    public void ingest(List<FileAdapter> adapters, String caller, String callee) {
        for (FileAdapter adapter : adapters) {
            executor.submit(() -> {
                File file = adapter.getFile();

                // Xác thực file thật sự là audio chuẩn
                if (!FileValidator.isValidAudio(file)) {
                    System.err.println("Bỏ qua file không hợp lệ: " + file.getName());
                    return;
                }

                // Tạo CallSession sau khi xác thực
                CallSession session = new CallSession(
                        UUID.randomUUID().toString(),
                        caller,
                        callee,
                        Instant.now(),
                        CallSessionState.INIT,
                        null,
                        file.getAbsolutePath()
                );

                try {
                    audioQueue.addTask(file, session);
                    System.out.println("Đã thêm vào queue: " + file.getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Thread bị gián đoạn khi thêm file vào queue");
                }
            });
        }
    }

    public AudioQueue getAudioQueue() {
        return audioQueue;
    }

    public void shutdown() {
        executor.shutdown();
    }
}
