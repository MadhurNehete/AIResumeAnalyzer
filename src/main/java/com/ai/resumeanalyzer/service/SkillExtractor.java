package com.ai.resumeanalyzer.service;

import com.ai.resumeanalyzer.serviceImpl.SkillExtractorImpl;
import com.ai.resumeanalyzer.util.PdfTextExtractor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SkillExtractor implements SkillExtractorImpl {

    private static final double FREQUENCY_SATURATION = 10.0;

    private final PdfTextExtractor pdfTextExtractor;

    public SkillExtractor(PdfTextExtractor pdfTextExtractor) {
        this.pdfTextExtractor = pdfTextExtractor;
    }
    private Map<String,List<String>> skillAliases ;

    private static final Map<String,Double> SECTION_WEIGH = Map.of(
            "skills",0.4,
            "experience",0.3,
            "projects",0.2,
            "summary",0.1
    );


    @PostConstruct
    @Override
    public void loadSkills() throws IOException {
        ObjectMapper mapper=new ObjectMapper();
        skillAliases=mapper.readValue(
                new ClassPathResource("skills.json").getInputStream(),
                new TypeReference<Map<String,List<String>>>(){});

    }
    @Override
    public Map<String,Double> extractSkills(String extractedText){
        String lowerText=extractedText.toLowerCase();
        Map<String,Double> skillScore=new HashMap<>();

        skillAliases.forEach((skill , aliases) -> {
                    int count = 0;

                    for (String alias : aliases) {
                        count +=countOccurence(lowerText,alias);
                    }
                    if (count>0){
                        skillScore.put(skill,Math.min(1.0,count/FREQUENCY_SATURATION));
                    }
                }
                );
        return skillScore.entrySet()
                .stream()
                .sorted(Map.Entry.<String,Double>comparingByValue().reversed())
                .collect(
                        LinkedHashMap::new,
                        (map,entry) -> map.put(entry.getKey(),entry.getValue()),
                        LinkedHashMap :: putAll
                );
//        return Skills.stream()
//                .filter(skill -> lowerText.contains(skill.toLowerCase()))
//                .collect(Collectors.toList());
    }

    public Map<String,Double> scoreCandidateSkills( String extractedText
            ,List<String> candidateSkills){
        String lowerText=extractedText.toLowerCase();
        Map<String,Double> scored = new HashMap<>();

        for (String skill : candidateSkills){
            int count =countOccurence(lowerText,skill.toLowerCase());

            if(count > 0){
                scored.put(skill,Math.min(1.0,count/FREQUENCY_SATURATION));
            }

        }
        return scored;
    }

    public Map<String,Double> extractSkillsWithSection(String text){

        Map<String,String> sections = pdfTextExtractor.splitSections(text);

        Map<String,Double> finalScore = new HashMap<>();

        skillAliases.forEach((skill,aliases) ->{

            double score = 0;
            for(Map.Entry<String,String> section : sections.entrySet()){
                int count = 0;
                for(String alias : aliases){
                    count += countOccurence(section.getValue().toLowerCase(),alias.toLowerCase());
                }
                if(count > 0){
                    double section_weigh = SECTION_WEIGH.getOrDefault(section.getKey(),0.0);
                    score += section_weigh * Math.min(1.0,count/FREQUENCY_SATURATION);
                }
            }
            if(score > 0){
                finalScore.put(skill,Math.min(1.0,score));
            }
        });
        return finalScore;
    }

    public double calculateConfidenceFromText(String skill, String text) {
        int count = countOccurence(text.toLowerCase(), skill.toLowerCase());
        return Math.min(1.0, count / FREQUENCY_SATURATION);
    }

    @Override
    public int countOccurence(String text,String word){
        String regex="\\b"+ Pattern.quote(word) +"\\b";
        Matcher matcher=Pattern.compile(regex).matcher(text);

        int count=0;
        while(matcher.find()){
            count++;
        }
        return count;
    }
}
