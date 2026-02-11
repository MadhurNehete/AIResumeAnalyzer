package com.ai.resumeanalyzer.model;

import jakarta.persistence.*;
import jakarta.validation.groups.Default;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysis {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long id;

     @Column(length = 10000)
     private String resumeText;

     @Column(length = 2000)
     private String jobDescription;

     private double matchPercentage;

     @Column(length = 2000)
     private String missingSkills;

     @Column(length = 2000)
     private String suggestions;

     private LocalDateTime createdAt =LocalDateTime.now();

}
