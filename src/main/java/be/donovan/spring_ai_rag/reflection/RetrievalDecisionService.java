package be.donovan.spring_ai_rag.reflection;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.RetrievalDecision;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RetrievalDecisionService {
    
    private final ChatModel chatModel;
    private final SemanticRagProperties properties;
    
    public RetrievalDecisionService(ChatModel chatModel, SemanticRagProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
    }
    
    /**
     * Determines the retrieval strategy for a given query
     */
    public RetrievalDecision decideStrategy(String query) {
        if (!properties.getReflection().getRetrievalDecision().isEnabled()) {
            // Default to searching vector store
            return RetrievalDecision.builder()
                    .strategy(RetrievalDecision.Strategy.SEARCH_VECTOR_STORE)
                    .confidence(1.0)
                    .reasoning("Retrieval decision disabled - defaulting to vector store search")
                    .build();
        }
        
        String promptTemplate = """
            Analyze the following query and determine the best retrieval strategy.
            
            Query: {query}
            
            Determine if this query requires:
            1. SEARCH_VECTOR_STORE: Domain-specific, recent, or custom information
            2. USE_TRAINING_DATA: General knowledge, common facts, or well-known information
            3. HYBRID: Combination of both
            
            Provide:
            - Strategy: SEARCH_VECTOR_STORE, USE_TRAINING_DATA, or HYBRID
            - Confidence: 0.0-1.0
            - Reasoning: Brief explanation
            
            Format:
            Strategy: <strategy>
            Confidence: <score>
            Reasoning: <explanation>
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of("query", query));
        
        var chatResponse = chatModel.call(prompt);
        String response = chatResponse.getResult().getOutput().toString();
        
        return parseDecisionResponse(response);
    }
    
    private RetrievalDecision parseDecisionResponse(String response) {
        RetrievalDecision.Strategy strategy = extractStrategy(response);
        double confidence = extractConfidence(response);
        String reasoning = extractReasoning(response);
        
        return RetrievalDecision.builder()
                .strategy(strategy)
                .confidence(confidence)
                .reasoning(reasoning)
                .build();
    }
    
    private RetrievalDecision.Strategy extractStrategy(String response) {
        String upper = response.toUpperCase();
        if (upper.contains("SEARCH_VECTOR_STORE") || upper.contains("VECTOR_STORE")) {
            return RetrievalDecision.Strategy.SEARCH_VECTOR_STORE;
        } else if (upper.contains("USE_TRAINING_DATA") || upper.contains("TRAINING_DATA")) {
            return RetrievalDecision.Strategy.USE_TRAINING_DATA;
        } else if (upper.contains("HYBRID")) {
            return RetrievalDecision.Strategy.HYBRID;
        }
        // Default
        return RetrievalDecision.Strategy.SEARCH_VECTOR_STORE;
    }
    
    private double extractConfidence(String response) {
        int index = response.indexOf("Confidence:");
        if (index == -1) {
            return 0.7; // Default confidence
        }
        
        String substring = response.substring(index + "Confidence:".length()).trim();
        StringBuilder number = new StringBuilder();
        for (char c : substring.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else if (number.length() > 0) {
                break;
            }
        }
        
        try {
            return Double.parseDouble(number.toString());
        } catch (NumberFormatException e) {
            return 0.7;
        }
    }
    
    private String extractReasoning(String response) {
        int index = response.indexOf("Reasoning:");
        if (index == -1) {
            return "No reasoning provided";
        }
        return response.substring(index + "Reasoning:".length()).trim();
    }
}

