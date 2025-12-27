package be.donovan.spring_ai_rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CorrectionResult {
    public enum ErrorType {
        HALLUCINATION,
        INCOMPLETE,
        INCONSISTENT,
        FACTUAL_ERROR
    }
    
    private boolean needsCorrection;
    private ErrorType errorType;
    private double confidence; // 0.0-1.0
    private List<String> suggestedImprovements;
    private String analysis; // Detailed analysis of the error
}

