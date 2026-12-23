
package com.example.AIResumeAnalyzer.controller;

import com.example.AIResumeAnalyzer.entity.User;
import com.example.AIResumeAnalyzer.entity.ResumeAnalysis;
import com.example.AIResumeAnalyzer.repository.UserRepository;
import com.example.AIResumeAnalyzer.repository.ResumeAnalysisRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProfileController {

    private final UserRepository userRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;

    public ProfileController(
            UserRepository userRepository,
            ResumeAnalysisRepository resumeAnalysisRepository) {
        this.userRepository = userRepository;
        this.resumeAnalysisRepository = resumeAnalysisRepository;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("loggedInUser");
        System.out.println("PROFILE USER ID: " + userId);

        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        List<ResumeAnalysis> analyses =
                resumeAnalysisRepository.findByUserIdOrderByAnalyzedAtDesc(userId);

        int totalResumes = analyses.size();

        double averageScore = analyses.stream()
                .mapToInt(ResumeAnalysis::getResumeScore)
                .average()
                .orElse(0);

        int bestMatch = analyses.stream()
                .mapToInt(ResumeAnalysis::getJobMatchPercentage)
                .max()
                .orElse(0);

        model.addAttribute("user", user);
        model.addAttribute("totalResumes", totalResumes);
        model.addAttribute("averageScore", Math.round(averageScore));
        model.addAttribute("bestMatch", bestMatch);

        return "profile";
    }
}
