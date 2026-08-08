package com.saiganesh.resume_screening_system;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final PdfService pdfService;
    private final ResumeMatchingService resumeMatchingService;
    private final GeminiService geminiService;

    public ResumeController(
            ResumeService resumeService,
            PdfService pdfService,
            ResumeMatchingService resumeMatchingService,
            GeminiService geminiService) {

        this.resumeService = resumeService;
        this.pdfService = pdfService;
        this.resumeMatchingService = resumeMatchingService;
        this.geminiService = geminiService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("skills") String skills) {

        try {

            String resumeText = pdfService.extractText(file);

            Resume resume = new Resume();

            resume.setName(name);
            resume.setEmail(email);
            resume.setSkills(skills);
            resume.setResumeFileName(file.getOriginalFilename());
            resume.setResumeText(resumeText);

            Resume savedResume = resumeService.saveResume(resume);

            return ResponseEntity.ok(
                    "Resume uploaded successfully. Resume ID: "
                            + savedResume.getId());

        } catch (IOException e) {

            return ResponseEntity.badRequest()
                    .body("Unable to read PDF: " + e.getMessage());
        }
    }
    
    @PostMapping("/ai-match/{resumeId}")
    public String aiMatchWithJobDescription(
            @PathVariable Long resumeId,
            @RequestBody String jobDescription) {

        return geminiService.analyzeResume(
                resumeId,
                jobDescription);
    }
}