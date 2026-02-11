package com.ai.resumeanalyzer.config;

import lombok.Getter;
import org.apache.logging.log4j.message.Message;

import java.awt.*;
import java.util.List;

@Getter
public class OpenAiResponse {

    private List<Choice> choices;

    @Getter
    public static class Choice{
        private Message message;

        @Getter
        public static class Message{
            private String content;

        }
    }
}
