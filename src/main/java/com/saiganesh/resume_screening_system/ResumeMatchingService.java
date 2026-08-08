package com.saiganesh.resume_screening_system;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ResumeMatchingService {

    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;

    public ResumeMatchingService(
            ResumeRepository resumeRepository,
            JobDescriptionRepository jobDescriptionRepository) {

        this.resumeRepository = resumeRepository;
        this.jobDescriptionRepository = jobDescriptionRepository;
    }

    public String matchResume(Long resumeId, Long jobId) {

        Resume resume = resumeRepository.findById(resumeId).orElse(null);

        JobDescription jobDescription =
                jobDescriptionRepository.findById(jobId).orElse(null);

        if (resume == null) {
            return "Resume not found with ID: " + resumeId;
        }

        if (jobDescription == null) {
            return "Job description not found with ID: " + jobId;
        }

        String resumeText = resume.getResumeText();

        if (resumeText == null || resumeText.isEmpty()) {
            return "Resume text is empty.";
        }

        String jobText = jobDescription.getDescription();

        if (jobText == null || jobText.isEmpty()) {
            return "Job description is empty.";
        }

        resumeText = resumeText.toLowerCase();
        jobText = jobText.toLowerCase();

        String[] skills = {
                "java",
                "spring",
                "spring boot",
                "mysql",
                "rest",
                "api",
                "dsa",
                "python",
                "javascript",
                "html",
                "css",
                "git",
                "docker"
        };

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        for (String skill : skills) {

            if (jobText.contains(skill)) {

                if (resumeText.contains(skill)) {
                    matchedSkills.add(skill);
                } else {
                    missingSkills.add(skill);
                }
            }
        }

        int totalRequiredSkills =
                matchedSkills.size() + missingSkills.size();

        double score = 0;

        if (totalRequiredSkills > 0) {
            score =
                ((double) matchedSkills.size()
                / totalRequiredSkills) * 100;
        }

        return String.format(
                "Resume Match Score: %.2f%%%nMatched Skills: %s%nMissing Skills: %s",
                score,
                matchedSkills,
                missingSkills
        );
    }
}