package be.donovan.spring_ai_rag.util;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SimilarityCalculator {
    
    /**
     * Calculates cosine similarity between two embedding vectors
     * @param embedding1 First embedding vector
     * @param embedding2 Second embedding vector
     * @return Cosine similarity score between 0.0 and 1.0
     */
    public double cosineSimilarity(List<Double> embedding1, List<Double> embedding2) {
        if (embedding1 == null || embedding2 == null) {
            throw new IllegalArgumentException("Embeddings cannot be null");
        }
        
        if (embedding1.size() != embedding2.size()) {
            throw new IllegalArgumentException(
                String.format("Embedding dimensions must match: %d != %d", 
                    embedding1.size(), embedding2.size())
            );
        }
        
        if (embedding1.isEmpty()) {
            return 0.0;
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < embedding1.size(); i++) {
            double val1 = embedding1.get(i);
            double val2 = embedding2.get(i);
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }
        
        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0.0) {
            return 0.0;
        }
        
        return dotProduct / denominator;
    }
    
    /**
     * Calculates cosine similarity between two double arrays
     */
    public double cosineSimilarity(double[] embedding1, double[] embedding2) {
        if (embedding1.length != embedding2.length) {
            throw new IllegalArgumentException("Embedding dimensions must match");
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += embedding1[i] * embedding1[i];
            norm2 += embedding2[i] * embedding2[i];
        }
        
        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0.0) {
            return 0.0;
        }
        
        return dotProduct / denominator;
    }
    
    /**
     * Calculates Euclidean distance between two embeddings
     */
    public double euclideanDistance(List<Double> embedding1, List<Double> embedding2) {
        if (embedding1.size() != embedding2.size()) {
            throw new IllegalArgumentException("Embedding dimensions must match");
        }
        
        double sumSquaredDiff = 0.0;
        for (int i = 0; i < embedding1.size(); i++) {
            double diff = embedding1.get(i) - embedding2.get(i);
            sumSquaredDiff += diff * diff;
        }
        
        return Math.sqrt(sumSquaredDiff);
    }
}

