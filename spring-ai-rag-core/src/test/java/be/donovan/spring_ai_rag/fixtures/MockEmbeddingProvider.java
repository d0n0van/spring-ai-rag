package be.donovan.spring_ai_rag.fixtures;

import be.donovan.spring_ai_rag.embedding.EmbeddingProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MockEmbeddingProvider implements EmbeddingProvider {
    
    private final Map<String, List<Double>> embeddings = new ConcurrentHashMap<>();
    private final int dimension;
    
    public MockEmbeddingProvider(int dimension) {
        this.dimension = dimension;
    }
    
    @Override
    public List<Double> embed(String text) {
        return embeddings.computeIfAbsent(text, k -> generateMockEmbedding(text));
    }
    
    @Override
    public List<List<Double>> embedBatch(List<String> texts) {
        List<List<Double>> results = new ArrayList<>();
        for (String text : texts) {
            results.add(embed(text));
        }
        return results;
    }
    
    @Override
    public int getDimension() {
        return dimension;
    }
    
    @Override
    public String getModelName() {
        return "mock-embedding-model";
    }
    
    private List<Double> generateMockEmbedding(String text) {
        // Generate deterministic mock embedding based on text hash
        List<Double> embedding = new ArrayList<>();
        int hash = text.hashCode();
        for (int i = 0; i < dimension; i++) {
            double value = Math.sin(hash + i) * 0.5 + 0.5; // Normalize to 0-1
            embedding.add(value);
        }
        return embedding;
    }
    
    public void setEmbedding(String text, List<Double> embedding) {
        embeddings.put(text, new ArrayList<>(embedding));
    }
}

