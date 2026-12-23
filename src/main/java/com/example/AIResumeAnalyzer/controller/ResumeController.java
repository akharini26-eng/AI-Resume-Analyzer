
package com.example.AIResumeAnalyzer.controller;

import jakarta.servlet.http.HttpSession;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.example.AIResumeAnalyzer.entity.ResumeAnalysis;
import com.example.AIResumeAnalyzer.repository.ResumeAnalysisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ResumeController {

    private final RestTemplate restTemplate = new RestTemplate();
    @Autowired
    private ResumeAnalysisRepository resumeAnalysisRepository;

    @GetMapping("/analyze")
    public String analyzePage(HttpSession session) {

        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        return "analyze";
    }

    
    @PostMapping("/analyze")
    public String uploadResume(
            @RequestParam("resume") MultipartFile file,
            @RequestParam(value = "jobDescription", required = false) String jobDescription,
            HttpSession session,
            Model model) {

        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        try {

            if (file.isEmpty()) {   
                model.addAttribute("error", "Please select a PDF file.");
                return "analyze";
            }

            String filename = file.getOriginalFilename();

            if (filename == null ||
                    !filename.toLowerCase().endsWith(".pdf")) {
                model.addAttribute("error", "Please upload a PDF file.");
                return "analyze";
            }

            // Extract text from PDF
            String extractedText;

            try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                PDFTextStripper stripper = new PDFTextStripper();
                extractedText = stripper.getText(document);
            }

            model.addAttribute("resumeText", extractedText);

            // Send extracted text to Python
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("resumeText", extractedText);
            requestBody.put("jobDescription", jobDescription == null ? "" : jobDescription);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request =
                    new HttpEntity<>(requestBody, headers);

            Map response = restTemplate.postForObject(
                    "http://127.0.0.1:5000/analyze",
                    request,
                    Map.class
            );

            // Get skills from Python response
            model.addAttribute("skills", response.get("skills"));
            model.addAttribute("totalSkills", response.get("totalSkills"));
            model.addAttribute("resumeScore", response.get("resumeScore"));
            model.addAttribute("feedback", response.get("feedback"));

            model.addAttribute("success", "Resume analyzed successfully!");

            model.addAttribute("matchedSkills",
                    response.get("matchedSkills"));

            model.addAttribute("missingSkills",
                    response.get("missingSkills"));

            model.addAttribute("jobMatchPercentage",
                    response.get("jobMatchPercentage"));

            model.addAttribute("recommendations",
                    response.get("recommendations"));

            model.addAttribute("improvementSuggestions",
                    response.get("improvementSuggestions"));

            System.out.println("Improvement Suggestions: "
                    + response.get("improvementSuggestions"));

                        // Save analysis in MySQL
            ResumeAnalysis analysis = new ResumeAnalysis();

            analysis.setUserId(
                    Long.valueOf(session.getAttribute("loggedInUser").toString())
            );

            analysis.setFileName(file.getOriginalFilename());

            analysis.setResumeScore(
                    ((Number) response.get("resumeScore")).intValue()
            );

            analysis.setTotalSkills(
                    ((Number) response.get("totalSkills")).intValue()
            );

            analysis.setJobMatchPercentage(
                    ((Number) response.get("jobMatchPercentage")).intValue()
            );

            analysis.setAnalyzedAt(LocalDateTime.now());

            resumeAnalysisRepository.save(analysis);

        } catch (Exception e) {

            e.printStackTrace();
            model.addAttribute("error",
                    "Resume analysis failed: " + e.getMessage());
        }

        return "analyze";
    }

}
