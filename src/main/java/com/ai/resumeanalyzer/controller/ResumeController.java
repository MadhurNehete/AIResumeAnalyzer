package com.ai.resumeanalyzer.controller;

import com.ai.resumeanalyzer.serviceImpl.SkillExtractorImpl;
import com.ai.resumeanalyzer.util.PdfTextExtractor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {


    private final PdfTextExtractor pdfTextExtractor;

    private final SkillExtractorImpl skillExtractorImpl;

    public ResumeController( PdfTextExtractor pdfTextExtractor, SkillExtractorImpl skillExtractorImpl){
        this.pdfTextExtractor=pdfTextExtractor;
        this.skillExtractorImpl=skillExtractorImpl;
    }


    @PostMapping("/upload")
    public ResponseEntity<Map<String,Object>> uploadResume(@RequestParam("file")MultipartFile file){
        String extractedText=pdfTextExtractor.extractText(file);
        Map<String,Double> skills=skillExtractorImpl.extractSkills(extractedText);

        HashMap<String,Object> response=new HashMap<>();
        response.put("skills",skills);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/text")
    public String Resume(@RequestParam("file")MultipartFile file){

        return pdfTextExtractor.extractText(file);
    }

}
