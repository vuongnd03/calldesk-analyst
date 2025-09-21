package com.example.service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.example.model.audio.convertwav.FFmpegHelper;
import com.example.model.audio.fillteraudio.MuteSegment.MuteSegmentFilter;
import com.example.model.audio.fillteraudio.NoiseReduction.NoiseReductionFilter;
import com.example.model.audio.fillteraudio.Normalize.NormalizeFilter;
import com.example.model.audio.fillteraudio.base.AudioFilterr;
import com.example.model.ingestion.adapter.AudioQueue;
import com.example.model.ingestion.adapter.FileAdapter;
import com.example.model.ingestion.adapter.IngestionServiceThreadpool;
import com.example.model.ingestion.scanfile.FileAudioSource;
import com.example.model.webhook.PollingClient;
import com.example.model.webhook.SubmitAndPollTask;
import com.fasterxml.jackson.databind.ObjectMapper;

// Service xử lý dữ liệu đầu vào và audio
public class CallService {
    private static final Logger LOGGER = Logger.getLogger(CallService.class.getName());
    private final IngestionServiceThreadpool service = new IngestionServiceThreadpool();

    // nạp file vào queue
    public void loadAudiosToQueue(String folderPath, String caller, String callee) {
        FileAudioSource source = new FileAudioSource(folderPath);
        List<File> files = source.fetchAudioFiles();

        if (files.isEmpty()) {
            System.out.println(" Không tìm thấy file audio trong thư mục: " + folderPath);
            return;
        }

        List<FileAdapter> adapters = new ArrayList<>();
        for (File f : files) {
            adapters.add(new FileAdapter(f.getAbsolutePath()));
        }

        service.ingest(adapters, caller, callee);
    }
    // xử lý filter + tạo preview với đa luồng
        public void processAudios(String normalizedFolder, String filteredFolder, String previewFolder) {
            AudioQueue queue = service.getAudioQueue();

            // các filter muốn áp dụng
            List<AudioFilterr> filters = List.of(
                    new NoiseReductionFilter(),
                    new NormalizeFilter(),
                    new MuteSegmentFilter()
            );

            ExecutorService executor = Executors.newFixedThreadPool(10); // tùy chỉnh số luồng
            try {
                while (!queue.isEmpty()) {
                    AudioQueue.AudioTask task = queue.poll();
                    if (task == null) break;

                    executor.submit(() -> {
                        try {
                            File original = task.getFile();

                            // bước 1: normalize về wav
                            File normalized = FFmpegHelper.normalizeAudio(original, normalizedFolder);

                            // bước 2: chạy filter tuần tự
                            File filtered = normalized;
                            for (AudioFilterr f : filters) {
                                filtered = f.apply(filtered, filteredFolder);
                            }

                            System.out.println("✅ Xử lý xong file: " + original.getName());

                        } catch (Exception e) {
                            LOGGER.log(Level.SEVERE, "Error processing file: " + task.getFile().getName(), e);
                        }
                    });
                }
            } finally {
                executor.shutdown();
                try {
                    executor.awaitTermination(30, TimeUnit.MINUTES);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.WARNING, "Thread pool bị ngắt khi chờ hoàn tất", e);
                }
            }
}

public void submitAndPollPreview(String filteredFolder, String previewFolder) {
    BlockingQueue<File> taskQueue = new LinkedBlockingQueue<>();
    ExecutorService workerPool = Executors.newFixedThreadPool(5); // số worker song song

    try {
        File folder = new File(filteredFolder);

        // Producer: nạp file vào queue
        if (folder.exists() && folder.isDirectory()) {
            for (File f : folder.listFiles((dir, name) ->
                    name.toLowerCase().endsWith(".wav") || name.toLowerCase().endsWith(".mp3"))) {
                if (f.isFile()) {
                    taskQueue.offer(f);
                }
            }
        }

        // Worker: lấy file từ queue, submit và poll
        Runnable worker = () -> {
            PollingClient client = new PollingClient();
            while (true) {
                try {
                    File f = taskQueue.poll(5, TimeUnit.SECONDS); // chờ 5s, nếu hết thì thoát
                    if (f == null) break;

                    // B1: Submit file
                    String taskId = SubmitAndPollTask.submitTask(f);
                    if (taskId == null) {
                        LOGGER.warning("Không nhận được task_id cho file: " + f.getName());
                        continue;
                    }

                    // B2: Poll đồng bộ
                    Map<String, Object> result = client.pollTaskResult(taskId);

                    // B3: Lưu JSON
                    if (result != null) {
                        File outDir = new File(previewFolder);
                        if (!outDir.exists()) outDir.mkdirs();

                        File outFile = new File(outDir, f.getName() + ".json");
                        ObjectMapper mapper = new ObjectMapper();
                        mapper.writerWithDefaultPrettyPrinter().writeValue(outFile, result);

                        System.out.println("📁 Đã lưu preview JSON cho " + f.getName() +
                                " -> " + outFile.getAbsolutePath());
                    } else {
                        LOGGER.warning("Không có kết quả cho file: " + f.getName());
                    }

                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Worker error khi xử lý file", e);
                }
            }
        };

        // Khởi chạy nhiều worker
        for (int i = 0; i < 5; i++) {
            workerPool.submit(worker);
        }

    } catch (Exception e) {
        LOGGER.log(Level.SEVERE, "Error in submitAndPollPreview", e);
    } finally {
        workerPool.shutdown();
        try {
            workerPool.awaitTermination(30, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
    
    public IngestionServiceThreadpool getService() {
        return service;
    }

    public void shutdown() {
        service.shutdown();
    }
}
