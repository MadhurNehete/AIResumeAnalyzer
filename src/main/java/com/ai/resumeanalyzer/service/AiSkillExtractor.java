package com.ai.resumeanalyzer.service;

import com.ai.resumeanalyzer.config.OpenAiRequest;
import com.ai.resumeanalyzer.config.OpenAiResponse;
import com.ai.resumeanalyzer.serviceImpl.AiSkillExtractorImpl;
import com.ai.resumeanalyzer.serviceImpl.SkillExtractorImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@Service
public class AiSkillExtractor implements AiSkillExtractorImpl {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    @Value("${openai.model}")
    private String model;


    private final RestTemplate restTemplate =new RestTemplate();

    private final SkillExtractorImpl skillExtractor;

    public AiSkillExtractor(SkillExtractorImpl skillExtractor){
        this.skillExtractor=skillExtractor;
    }

    public Map<String,Double> extractSkillsUsingAi(String extractedText) {

        String prompt = """
                Extract technical skills from the following resume text.
                Return ONLY a comma-separated list of skill names.
                Do not add explanations.
                Resume:
                """ + extractedText;

        Map<String, String> systemMsg = Map.of(
                "role", "system",
                "content", "You are an expert resume parser"
        );

        Map<String, String> userMsg = Map.of(
                "role", "user",
                "content", prompt
        );

        OpenAiRequest request = new OpenAiRequest(model,
                List.of(systemMsg, userMsg));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<OpenAiRequest> entity = new HttpEntity<>(request, headers);
        try {
            ResponseEntity<OpenAiResponse> response = restTemplate
                    .postForEntity(apiUrl, entity, OpenAiResponse.class);

            String content = Objects.requireNonNull(response
                            .getBody())
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            List<String> aiSkills = Arrays.stream(content.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            return skillExtractor.scoreCandidateSkills(extractedText,aiSkills);

        } catch (HttpClientErrorException.TooManyRequests ex) {

            System.out.print("Using Rule Based Extraction,AI Failed");



            return skillExtractor.extractSkills(extractedText);

        }


    }
}
