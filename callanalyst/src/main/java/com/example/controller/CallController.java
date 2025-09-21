package com.example.controller;

import com.example.service.CallService;

public class CallController {
    private final CallService callService;

    public CallController(CallService callService) {
        this.callService = callService;
    }

    public void ingestFolder(String folderPath, String caller, String callee) {
        callService.loadAudiosToQueue(folderPath, caller, callee);
    }

    public void processAll() {
        String normalized = "D:/normalized";
        String filtered   = "D:/filtered";
        String preview    = "D:/preview";
        callService.processAudios(normalized, filtered, preview);
    }

    public void previewAll() {
            String filtered = "D:/filtered";
            String preview  = "D:/preview";
            callService.submitAndPollPreview(filtered, preview);
    }
    public void shutdownService() {
        callService.shutdown();
    }
}
