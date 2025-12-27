package be.donovan.spring_ai_rag.search;

import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class KeywordSearchProvider {
    
    private final VectorStore vectorStore;
    
    public KeywordSearchProvider(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }
    
    public List<SemanticParagraph> search(String query, int topK) {
        // Simple keyword matching - extract keywords and search
        Set<String> keywords = extractKeywords(query);
        
        // Get all documents (simplified - in production, use proper keyword index)
        // TODO: Update based on actual Spring AI VectorStore API version
        // Placeholder implementation - needs actual API integration
        List<org.springframework.ai.document.Document> allDocs = List.of();
        
        // Score by keyword matches
        Map<String, Double> scores = new HashMap<>();
        for (org.springframework.ai.document.Document doc : allDocs) {
            String content = extractDocumentContent(doc);
            if (content == null || content.isEmpty()) {
                continue;
            }
            String contentLower = content.toLowerCase();
            double score = 0.0;
            for (String keyword : keywords) {
                if (contentLower.contains(keyword.toLowerCase())) {
                    score += 1.0;
                }
            }
            if (score > 0) {
                scores.put(content, score);
            }
        }
        
        // Return top K
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topK)
                .map(entry -> SemanticParagraph.builder()
                        .content(entry.getKey())
                        .build())
                .toList();
    }
    
    private String extractDocumentContent(org.springframework.ai.document.Document doc) {
        try {
            java.lang.reflect.Field contentField = doc.getClass().getDeclaredField("content");
            contentField.setAccessible(true);
            return (String) contentField.get(doc);
        } catch (Exception e) {
            return doc.toString();
        }
    }
    
    private Set<String> extractKeywords(String query) {
        // Simple keyword extraction - remove stop words
        Set<String> stopWords = Set.of("the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with", "by");
        return Arrays.stream(query.toLowerCase().split("\\s+"))
                .filter(word -> word.length() > 2 && !stopWords.contains(word))
                .collect(Collectors.toSet());
    }
}

