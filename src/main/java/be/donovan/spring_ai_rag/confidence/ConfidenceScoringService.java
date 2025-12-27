package be.donovan.spring_ai_rag.confidence;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.DocumentGrade;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConfidenceScoringService {
    
    private final SemanticRagProperties properties;
    
    public ConfidenceScoringService(SemanticRagProperties properties) {
        this.properties = properties;
    }
    
    public double calculateConfidence(
            String query,
            String response,
            List<SemanticParagraph> sources,
            List<DocumentGrade> grades) {
        
        if (!properties.getConfidence().isEnabled()) {
            return 1.0;
        }
        
        // Factor 1: Average relevance of sources
        double avgRelevance = grades.stream()
                .mapToDouble(DocumentGrade::getRelevanceScore)
                .average()
                .orElse(0.0);
        
        // Factor 2: Number of sources
        double sourceCountScore = Math.min(1.0, sources.size() / 5.0);
        
        // Factor 3: Consistency (simplified - check if sources agree)
        double consistencyScore = 0.8; // Simplified
        
        // Combined score
        return (avgRelevance * 0.5 + sourceCountScore * 0.3 + consistencyScore * 0.2);
    }
}

