
package com.example.AIResumeAnalyzer.repository;

import com.example.AIResumeAnalyzer.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResumeAnalysisRepository
        extends JpaRepository<ResumeAnalysis, Long> {

    List<ResumeAnalysis> findByUserIdOrderByAnalyzedAtDesc(Long userId);
}
