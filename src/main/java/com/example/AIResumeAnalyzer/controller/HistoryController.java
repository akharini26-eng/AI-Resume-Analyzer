
package com.example.AIResumeAnalyzer.controller;

import com.example.AIResumeAnalyzer.repository.ResumeAnalysisRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.AIResumeAnalyzer.entity.ResumeAnalysis;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
@Controller
public class HistoryController {

    private final ResumeAnalysisRepository repository;

    public HistoryController(ResumeAnalysisRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/history")
    public String showHistory(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("loggedInUser");

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "analyses",
                repository.findByUserIdOrderByAnalyzedAtDesc(userId)
        );

        return "history";
    }
    

    @GetMapping("/history/download/{id}")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable Long id,
            HttpSession session) throws IOException {

        Long userId = (Long) session.getAttribute("loggedInUser");

        if (userId == null) {
            return ResponseEntity.status(401).build();
        }

        ResumeAnalysis analysis = repository.findById(id)
                .filter(item -> item.getUserId().equals(userId))
                .orElse(null);

        if (analysis == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDType1Font font =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            PDType1Font boldFont =
                    new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            try (PDPageContentStream content =
                        new PDPageContentStream(document, page)) {

                content.beginText();
                content.setFont(boldFont, 20);
                content.newLineAtOffset(50, 740);
                content.showText("AI Resume Analysis Report");

                content.setFont(font, 12);
                content.newLineAtOffset(0, -45);
                content.showText("Resume: " + analysis.getFileName());

                content.newLineAtOffset(0, -30);
                content.showText(
                        "Resume Score: " + analysis.getResumeScore() + "/100");

                content.newLineAtOffset(0, -30);
                content.showText(
                        "Total Skills: " + analysis.getTotalSkills());

                content.newLineAtOffset(0, -30);
                content.showText(
                        "Job Match: " + analysis.getJobMatchPercentage() + "%");

                content.newLineAtOffset(0, -30);
                content.showText(
                        "Analysis Date: " + analysis.getAnalyzedAt());

                content.endText();
            }

            document.save(output);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=resume-analysis-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(output.toByteArray());
    }

}
