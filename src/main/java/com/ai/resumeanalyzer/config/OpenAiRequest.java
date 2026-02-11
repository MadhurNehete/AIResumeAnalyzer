package com.ai.resumeanalyzer.config;

import java.util.List;
import java.util.Map;

public class OpenAiRequest {

    private String model;
    private List<Map<String,String>> messages;

    public OpenAiRequest(String model, List<Map<String, String>> messages) {
        this.model = model;
        this.messages = messages;
    }

    public String getModel() {
        return model;
    }

    public List<Map<String, String>> getMessages() {
        return messages;
    }
}
