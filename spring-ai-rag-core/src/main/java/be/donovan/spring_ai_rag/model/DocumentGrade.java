package be.donovan.spring_ai_rag.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentGrade {
    private SemanticParagraph document;
    private double relevanceScore; // 0.0-1.0
    private double completenessScore; // 0.0-1.0
    private double overallScore; // Combined score
    private String reasoning; // LLM explanation of the grade
    
    public boolean isAboveThreshold(double threshold) {
        return overallScore >= threshold;
    }
}

