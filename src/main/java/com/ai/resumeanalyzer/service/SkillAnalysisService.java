package com.ai.resumeanalyzer.service;

import com.ai.resumeanalyzer.serviceImpl.AiSkillExtractorImpl;
import com.ai.resumeanalyzer.serviceImpl.SkillAnalysisServiceImpl;
import com.ai.resumeanalyzer.serviceImpl.SkillExtractorImpl;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
@Service
public class SkillAnalysisService implements SkillAnalysisServiceImpl {

    private final SkillExtractorImpl skillExtractor;
    private final AiSkillExtractorImpl aiSkillExtractor;

    public SkillAnalysisService(SkillExtractorImpl skillExtractor, AiSkillExtractorImpl aiSkillExtractor) {
        this.skillExtractor = skillExtractor;
        this.aiSkillExtractor = aiSkillExtractor;
    }

    Map<String,Double> ruleBasedSkills = new HashMap<>();
    Map<String,Double> aiBasedSkills = new HashMap<>();
    public Map<String,Double> analyzeSkills(String text){

        try {
            ruleBasedSkills.putAll(skillExtractor.extractSkillsWithSection(text));

            Map<String, Double> aiResult = aiSkillExtractor.extractSkillsUsingAi(text);
            if (aiResult != null) {
                aiBasedSkills.putAll(aiResult);
            }
        } catch (Exception ex) {
            System.out.println("AI extraction failed, using rule-based only: " + ex.getMessage());
        }
        aiBasedSkills.forEach((skill,score) ->
                ruleBasedSkills.merge(skill ,score,Math::max));

        ruleBasedSkills.replaceAll(
                (k,v) -> Math.round(v*100.0)/100.0);
        return ruleBasedSkills;
    }
}
