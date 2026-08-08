package com.saiganesh.resume_screening_system;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobDescriptionController {

    private final JobDescriptionRepository jobDescriptionRepository;

    public JobDescriptionController(
            JobDescriptionRepository jobDescriptionRepository) {

        this.jobDescriptionRepository = jobDescriptionRepository;
    }

    @GetMapping
    public List<JobDescription> getAllJobs() {
        return jobDescriptionRepository.findAll();
    }
}