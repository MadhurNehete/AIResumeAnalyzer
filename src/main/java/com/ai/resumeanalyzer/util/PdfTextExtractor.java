package com.ai.resumeanalyzer.util;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PdfTextExtractor {

    private final  Tika tika=new Tika();

    public String extractText(MultipartFile file){
        try {
                return tika.parseToString(file.getInputStream());
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract text from the file: "+file.getOriginalFilename(),e);
        }
    }

    private String extractSection(String text,String header){
        String regex = header + "\\s*[:\\n](.*?)(\\n[A-Z][a-z]+|$)";
        Matcher matcher = Pattern.compile(regex,Pattern.DOTALL).matcher(text);
        return matcher.find()? matcher.group(1) :"";

    }

    public Map<String,String> splitSections(String text){
        Map<String,String> sections = new HashMap<>();

        String lower = text.toLowerCase();

        sections.put("skills",extractSection(lower,"skills"));
        sections.put("experience",extractSection(lower,"experience"));
        sections.put("projects",extractSection(lower,"projects"));
        sections.put("summary",extractSection(lower,"summary"));

        return sections;
    }

}
