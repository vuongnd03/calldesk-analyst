package com.example.model.ingestion.adapter;
import java.io.File;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import com.example.model.core.CallSession;

public class AudioQueue {
    private final BlockingQueue<AudioTask> queue = new LinkedBlockingQueue<>();

    public void addTask(File file, CallSession session) throws InterruptedException {
        queue.put(new AudioTask(file, session));
    }

    public AudioTask getNextTask() throws InterruptedException {
        return queue.take();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    // Non-blocking poll for next task; returns null if none
    public AudioTask poll() {
        return queue.poll();
    }

    // Inner class để đóng gói file + session
    public static class AudioTask {
        private final File file;
        private final CallSession session;

        public AudioTask(File file, CallSession session) {
            this.file = file;
            this.session = session;
        }

        public File getFile() { return file; }
        public CallSession getSession() { return session; }
    }
}
