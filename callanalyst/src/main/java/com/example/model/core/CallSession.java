package com.example.model.core;

import java.time.Instant;

public class CallSession {
    public final String id;
    public final String caller;
    public final String callee;
    public final Instant start;
    private Instant end;
    private CallSessionState state;
    private final String filePath;

    public CallSession(String id, String caller, String callee, Instant start,CallSessionState state, Instant end, String filePath) {
        this.id = id;
        this.caller = caller;
        this.callee = callee;
        this.start = start;
        this.end = end;
        this.state = state;
        this.filePath = filePath;
    }
    public void activate() {
        this.state = CallSessionState.ACTIVE;
        System.out.println("CallSession ACTIVE for file: " + filePath);
    }


    public void end(Instant when) {
        this.end = when;
        this.state = CallSessionState.ENDED;
        System.out.println("CallSession ENDED for file: " + filePath);
    }
    public String getFilePath() {
        return filePath;
    }
    
    public Instant getEnd() {
        return end;
    }
    
    public CallSessionState getState() {
        return state;
    }
}
