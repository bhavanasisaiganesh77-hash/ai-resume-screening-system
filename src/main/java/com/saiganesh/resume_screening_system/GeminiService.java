package com.saiganesh.resume_screening_system;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final ChatClient chatClient;
    private final ResumeRepository resumeRepository;

    public GeminiService(
            ChatClient.Builder chatClientBuilder,
            ResumeRepository resumeRepository) {

        this.chatClient = chatClientBuilder.build();
        this.resumeRepository = resumeRepository;
    }

    // Analyze resume text + job description
    public String analyzeResume(
            String resumeText,
            String jobDescription) {

        String prompt = """
                Analyze the following resume against the job description.

                RESUME:
                %s

                JOB DESCRIPTION:
                %s

                Give:

                1. Overall match percentage
                2. Matched skills
                3. Missing skills
                4. Short explanation
                5. Suggestions to improve the resume

                Provide a clear and professional analysis.
                """.formatted(resumeText, jobDescription);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    // Analyze resume using Resume ID + pasted Job Description
    public String analyzeResume(
            Long resumeId,
            String jobDescription) {

        Resume resume = resumeRepository
                .findById(resumeId)
                .orElse(null);

        if (resume == null) {
            return "Resume not found for ID: " + resumeId;
        }

        String resumeText = resume.getResumeText();

        if (resumeText == null || resumeText.trim().isEmpty()) {
            return "Resume text is empty.";
        }

        return analyzeResume(
                resumeText,
                jobDescription);
    }

    // Gemini test
    public String analyzeResume(String jobDescription) {

        String prompt = """
                Analyze this job description and identify
                the important skills required:

                %s
                """.formatted(jobDescription);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}