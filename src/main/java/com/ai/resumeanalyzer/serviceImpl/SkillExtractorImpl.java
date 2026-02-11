package com.ai.resumeanalyzer.serviceImpl;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface SkillExtractorImpl {

    public Map<String,Double> extractSkills(String extractedText);

    public void loadSkills() throws IOException;

    public Map<String,Double> scoreCandidateSkills( String extractedText
            ,List<String> candidateSkills);

    public int countOccurence(String text,String word);

    public Map<String,Double> extractSkillsWithSection(String text);

    public double calculateConfidenceFromText(String skill, String text);
}
