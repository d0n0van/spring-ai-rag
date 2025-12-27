package be.donovan.spring_ai_rag.context;

import be.donovan.spring_ai_rag.model.DocumentGrade;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class ContextOptimizer {
    
    public List<SemanticParagraph> optimize(
            List<SemanticParagraph> chunks,
            List<DocumentGrade> grades,
            int maxTokens) {
        
        // Create a map of chunk to grade
        Map<String, DocumentGrade> gradeMap = grades.stream()
                .collect(Collectors.toMap(
                        g -> g.getDocument().getContent(),
                        g -> g,
                        (g1, g2) -> g1.getOverallScore() > g2.getOverallScore() ? g1 : g2
                ));
        
        // Sort by relevance score
        List<SemanticParagraph> sorted = chunks.stream()
                .sorted((c1, c2) -> {
                    double score1 = gradeMap.getOrDefault(c1.getContent(), 
                            DocumentGrade.builder().overallScore(0.0).build()).getOverallScore();
                    double score2 = gradeMap.getOrDefault(c2.getContent(),
                            DocumentGrade.builder().overallScore(0.0).build()).getOverallScore();
                    return Double.compare(score2, score1);
                })
                .toList();
        
        // Select top chunks within token limit
        List<SemanticParagraph> optimized = new ArrayList<>();
        int currentTokens = 0;
        
        for (SemanticParagraph chunk : sorted) {
            int chunkTokens = estimateTokens(chunk.getContent());
            if (currentTokens + chunkTokens <= maxTokens) {
                optimized.add(chunk);
                currentTokens += chunkTokens;
            } else {
                break;
            }
        }
        
        return optimized;
    }
    
    private int estimateTokens(String text) {
        // Simple estimation: ~4 characters per token
        return text.length() / 4;
    }
}

