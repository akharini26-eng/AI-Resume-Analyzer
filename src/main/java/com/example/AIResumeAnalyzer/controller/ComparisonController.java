
package com.example.AIResumeAnalyzer.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

@Controller
public class ComparisonController {

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/compare")
    public String compareResumes(
            @RequestParam("resumeA") MultipartFile resumeA,
            @RequestParam("resumeB") MultipartFile resumeB,
            HttpSession session,
            Model model) throws Exception {

        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        if (resumeA.isEmpty() || resumeB.isEmpty()
                || !resumeA.getOriginalFilename().toLowerCase().endsWith(".pdf")
                || !resumeB.getOriginalFilename().toLowerCase().endsWith(".pdf")) {

            model.addAttribute("error", "Please upload two valid PDF resumes.");
            return "compare";
        }

        // Extract Resume A text
        String textA;

        try (PDDocument document = Loader.loadPDF(resumeA.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            textA = stripper.getText(document);
        }

        // Extract Resume B text
        String textB;

        try (PDDocument document = Loader.loadPDF(resumeB.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            textB = stripper.getText(document);
        }

        // Analyze both resumes
        Map<String, Object> responseA = analyzeResume(textA);
        Map<String, Object> responseB = analyzeResume(textB);

        List<String> skillsA =
                (List<String>) responseA.get("skills");

        List<String> skillsB =
                (List<String>) responseB.get("skills");

        // Find common skills
        List<String> commonSkills = new ArrayList<>(skillsA);
        commonSkills.retainAll(skillsB);

        // Find skills unique to Resume A
        List<String> uniqueA = new ArrayList<>(skillsA);
        uniqueA.removeAll(skillsB);

        // Find skills unique to Resume B
        List<String> uniqueB = new ArrayList<>(skillsB);
        uniqueB.removeAll(skillsA);

        // Send results to HTML page
        model.addAttribute("resumeAName", resumeA.getOriginalFilename());
        model.addAttribute("resumeBName", resumeB.getOriginalFilename());

        model.addAttribute("skillsA", skillsA);
        model.addAttribute("skillsB", skillsB);

        model.addAttribute("scoreA", responseA.get("resumeScore"));
        model.addAttribute("scoreB", responseB.get("resumeScore"));

        model.addAttribute("commonSkills", commonSkills);
        model.addAttribute("uniqueA", uniqueA);
        model.addAttribute("uniqueB", uniqueB);

        return "compare-result";
    }

    private Map<String, Object> analyzeResume(String resumeText) {

        Map<String, String> requestBody = new HashMap<>();

        requestBody.put("resumeText", resumeText);
        requestBody.put("jobDescription", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(requestBody, headers);

        return restTemplate.postForObject(
                "http://127.0.0.1:5000/analyze",
                request,
                Map.class
        );
    }
}
