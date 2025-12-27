package be.donovan.spring_ai_rag.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RetrievalDecision {
    public enum Strategy {
        SEARCH_VECTOR_STORE,
        USE_TRAINING_DATA,
        HYBRID
    }
    
    private Strategy strategy;
    private double confidence; // 0.0-1.0
    private String reasoning; // LLM explanation of the decision
}

