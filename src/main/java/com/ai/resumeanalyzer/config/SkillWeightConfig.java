package com.ai.resumeanalyzer.config;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SkillWeightConfig {

    private final Map<String,Double> SECTION_WEIGH = Map.of(
            "skills",0.4,
            "experience",0.3,
            "projects",0.2,
            "summary",0.1
    );

    public Map<String, Double> getSECTION_WEIGH() {
        return SECTION_WEIGH;
    }
}
