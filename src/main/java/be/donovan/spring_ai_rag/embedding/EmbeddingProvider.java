package be.donovan.spring_ai_rag.embedding;

import java.util.List;

public interface EmbeddingProvider {
    /**
     * Generates an embedding for a single text
     */
    List<Double> embed(String text);
    
    /**
     * Generates embeddings for multiple texts
     */
    List<List<Double>> embedBatch(List<String> texts);
    
    /**
     * Returns the dimension of embeddings produced by this provider
     */
    int getDimension();
    
    /**
     * Returns the model name being used
     */
    String getModelName();
}

