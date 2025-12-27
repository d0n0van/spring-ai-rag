package be.donovan.spring_ai_rag.reranking;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RerankingService {
    
    private final SemanticRagProperties properties;
    
    public RerankingService(SemanticRagProperties properties) {
        this.properties = properties;
    }
    
    public List<SemanticParagraph> rerank(String query, List<SemanticParagraph> documents) {
        if (!properties.getReranking().isEnabled()) {
            return documents;
        }
        
        int depth = properties.getReranking().getDepth();
        List<SemanticParagraph> toRerank = documents.stream()
                .limit(depth)
                .toList();
        
        if (properties.getReranking().getMethod().equals("CROSS_ENCODER")) {
            return crossEncoderRerank(query, toRerank);
        } else {
            return llmRerank(query, toRerank);
        }
    }
    
    private List<SemanticParagraph> crossEncoderRerank(String query, List<SemanticParagraph> documents) {
        // Simplified - in production, use actual cross-encoder model
        // For now, just return as-is (would need actual cross-encoder implementation)
        return documents;
    }
    
    private List<SemanticParagraph> llmRerank(String query, List<SemanticParagraph> documents) {
        // Simplified - in production, use LLM to score each document
        // For now, just return as-is
        return documents;
    }
}

