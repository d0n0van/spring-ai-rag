package be.donovan.spring_ai_rag.search;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.embedding.EmbeddingService;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import be.donovan.spring_ai_rag.util.SimilarityCalculator;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HybridSearchService {
    
    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;
    private final KeywordSearchProvider keywordSearchProvider;
    private final SimilarityCalculator similarityCalculator;
    private final SemanticRagProperties properties;
    
    public HybridSearchService(
            VectorStore vectorStore,
            EmbeddingService embeddingService,
            KeywordSearchProvider keywordSearchProvider,
            SimilarityCalculator similarityCalculator,
            SemanticRagProperties properties) {
        this.vectorStore = vectorStore;
        this.embeddingService = embeddingService;
        this.keywordSearchProvider = keywordSearchProvider;
        this.similarityCalculator = similarityCalculator;
        this.properties = properties;
    }
    
    public List<SemanticParagraph> hybridSearch(String query, int topK) {
        if (!properties.getSearch().getHybrid().isEnabled()) {
            // Fall back to semantic search only
            return semanticSearch(query, topK);
        }
        
        // Semantic search
        List<SemanticParagraph> semanticResults = semanticSearch(query, topK * 2);
        
        // Keyword search
        List<SemanticParagraph> keywordResults = keywordSearch(query, topK * 2);
        
        // Reciprocal Rank Fusion
        return reciprocalRankFusion(semanticResults, keywordResults, topK);
    }
    
    private List<SemanticParagraph> semanticSearch(String query, int topK) {
        // TODO: Update based on actual Spring AI VectorStore API version
        // Placeholder implementation - needs actual API integration
        List<org.springframework.ai.document.Document> docs = List.of();
        List<SemanticParagraph> results = new ArrayList<>();
        for (org.springframework.ai.document.Document doc : docs) {
            String content = extractDocumentContent(doc);
            results.add(SemanticParagraph.builder()
                    .content(content != null ? content : "")
                    .build());
        }
        return results;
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
    
    private List<SemanticParagraph> keywordSearch(String query, int topK) {
        return keywordSearchProvider.search(query, topK);
    }
    
    private List<SemanticParagraph> reciprocalRankFusion(
            List<SemanticParagraph> semanticResults,
            List<SemanticParagraph> keywordResults,
            int topK) {
        
        Map<String, Double> scores = new HashMap<>();
        int k = 60; // RRF constant
        
        // Add semantic scores
        for (int i = 0; i < semanticResults.size(); i++) {
            String content = semanticResults.get(i).getContent();
            double weight = properties.getSearch().getHybrid().getSemanticWeight();
            scores.put(content, scores.getOrDefault(content, 0.0) + 
                    weight / (k + i + 1));
        }
        
        // Add keyword scores
        for (int i = 0; i < keywordResults.size(); i++) {
            String content = keywordResults.get(i).getContent();
            double weight = properties.getSearch().getHybrid().getKeywordWeight();
            scores.put(content, scores.getOrDefault(content, 0.0) + 
                    weight / (k + i + 1));
        }
        
        // Sort by score and return top K
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topK)
                .map(entry -> SemanticParagraph.builder()
                        .content(entry.getKey())
                        .build())
                .toList();
    }
}

