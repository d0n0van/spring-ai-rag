package be.donovan.spring_ai_rag.embedding;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {
    
    private final EmbeddingProvider embeddingProvider;
    
    public EmbeddingService(EmbeddingProvider embeddingProvider) {
        this.embeddingProvider = embeddingProvider;
    }
    
    /**
     * Generates an embedding for a single text
     */
    public List<Double> embed(String text) {
        return embeddingProvider.embed(text);
    }
    
    /**
     * Generates embeddings for multiple texts
     */
    public List<List<Double>> embedBatch(List<String> texts) {
        return embeddingProvider.embedBatch(texts);
    }
    
    /**
     * Returns the dimension of embeddings
     */
    public int getDimension() {
        return embeddingProvider.getDimension();
    }
    
    /**
     * Returns the model name being used
     */
    public String getModelName() {
        return embeddingProvider.getModelName();
    }
}

