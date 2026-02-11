package com.ai.resumeanalyzer.serviceImpl;

import java.util.Map;

public interface AiSkillExtractorImpl {

    public Map<String,Double> extractSkillsUsingAi(String extractedText);

}
