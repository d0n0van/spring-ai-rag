package be.donovan.spring_ai_rag.cache;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.embedding.EmbeddingService;
import be.donovan.spring_ai_rag.util.SimilarityCalculator;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IntelligentCacheService {
    
    private final Map<String, List<Double>> embeddingCache = new ConcurrentHashMap<>();
    private final Map<String, String> queryResultCache = new ConcurrentHashMap<>();
    private final EmbeddingService embeddingService;
    private final SimilarityCalculator similarityCalculator;
    private final SemanticRagProperties properties;
    
    public IntelligentCacheService(
            EmbeddingService embeddingService,
            SimilarityCalculator similarityCalculator,
            SemanticRagProperties properties) {
        this.embeddingService = embeddingService;
        this.similarityCalculator = similarityCalculator;
        this.properties = properties;
    }
    
    public List<Double> getOrComputeEmbedding(String text) {
        if (!properties.getCache().isEnabled()) {
            return embeddingService.embed(text);
        }
        
        return embeddingCache.computeIfAbsent(text, k -> embeddingService.embed(k));
    }
    
    public Optional<String> findSimilarCachedQuery(String query, double threshold) {
        if (!properties.getCache().isEnabled()) {
            return Optional.empty();
        }
        
        List<Double> queryEmbedding = getOrComputeEmbedding(query);
        
        for (Map.Entry<String, String> entry : queryResultCache.entrySet()) {
            List<Double> cachedEmbedding = getOrComputeEmbedding(entry.getKey());
            double similarity = similarityCalculator.cosineSimilarity(queryEmbedding, cachedEmbedding);
            if (similarity >= threshold) {
                return Optional.of(entry.getValue());
            }
        }
        
        return Optional.empty();
    }
    
    public void cacheQueryResult(String query, String result) {
        if (properties.getCache().isEnabled()) {
            queryResultCache.put(query, result);
            // Limit cache size
            if (queryResultCache.size() > properties.getCache().getQueryCacheSize()) {
                String oldest = queryResultCache.keySet().iterator().next();
                queryResultCache.remove(oldest);
            }
        }
    }
}

