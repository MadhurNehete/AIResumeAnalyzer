package com.ai.resumeanalyzer.controller;

import com.ai.resumeanalyzer.serviceImpl.SkillAnalysisServiceImpl;
import com.ai.resumeanalyzer.util.PdfTextExtractor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final PdfTextExtractor pdfTextExtractor;


    private final SkillAnalysisServiceImpl skillAnalysisService;

    public AiController(PdfTextExtractor pdfTextExtractor , SkillAnalysisServiceImpl skillAnalysisService) {
        this.pdfTextExtractor = pdfTextExtractor;
        this.skillAnalysisService = skillAnalysisService;
    }


    @PostMapping(
            value = "/extract-skills",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String,Double> extractSkillsFromPdf(
            @RequestParam("file") MultipartFile file
    ) throws Exception {

        String resumeText = pdfTextExtractor.extractText(file);

        return skillAnalysisService.analyzeSkills(resumeText);
    }

}
