package be.donovan.spring_ai_rag.query;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class QueryUnderstandingService {
    
    private final ChatModel chatModel;
    private final SemanticRagProperties properties;
    
    public QueryUnderstandingService(ChatModel chatModel, SemanticRagProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
    }
    
    public QueryIntent understandQuery(String query) {
        if (!properties.getQuery().getUnderstanding().isEnabled()) {
            return QueryIntent.builder()
                    .originalQuery(query)
                    .intentType("FACTUAL")
                    .confidence(1.0)
                    .build();
        }
        
        String promptTemplate = """
            Analyze the following query and classify its intent.
            
            Query: {query}
            
            Classify as one of: FACTUAL, ANALYTICAL, COMPARATIVE, PROCEDURAL
            
            Provide:
            - Intent Type: <type>
            - Confidence: <score>
            - Key Entities: <list>
            - Key Concepts: <list>
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of("query", query));
        var chatResponse = chatModel.call(prompt);
        String response = chatResponse.getResult().getOutput().toString();
        
        return parseIntent(query, response);
    }
    
    private QueryIntent parseIntent(String originalQuery, String response) {
        String intentType = extractValue(response, "Intent Type:");
        double confidence = extractDouble(response, "Confidence:");
        List<String> entities = extractList(response, "Key Entities:");
        List<String> concepts = extractList(response, "Key Concepts:");
        
        return QueryIntent.builder()
                .originalQuery(originalQuery)
                .intentType(intentType)
                .confidence(confidence)
                .entities(entities)
                .concepts(concepts)
                .build();
    }
    
    private String extractValue(String response, String label) {
        int index = response.indexOf(label);
        if (index == -1) return "FACTUAL";
        String substring = response.substring(index + label.length()).trim();
        return substring.split("\n")[0].trim();
    }
    
    private double extractDouble(String response, String label) {
        int index = response.indexOf(label);
        if (index == -1) return 0.7;
        String substring = response.substring(index + label.length()).trim();
        try {
            return Double.parseDouble(substring.split("\\s")[0]);
        } catch (Exception e) {
            return 0.7;
        }
    }
    
    private List<String> extractList(String response, String label) {
        int index = response.indexOf(label);
        if (index == -1) return List.of();
        String substring = response.substring(index + label.length()).trim();
        return substring.lines()
                .filter(line -> !line.trim().isEmpty())
                .map(String::trim)
                .limit(10)
                .toList();
    }
    
    @lombok.Data
    @lombok.Builder
    public static class QueryIntent {
        private String originalQuery;
        private String intentType;
        private double confidence;
        private List<String> entities;
        private List<String> concepts;
    }
}

