package be.donovan.spring_ai_rag.embedding;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OllamaEmbeddingProvider implements EmbeddingProvider {
    
    private final EmbeddingModel embeddingModel;
    private final String modelName;
    
    public OllamaEmbeddingProvider(
            @Value("${spring.ai.ollama.embedding.model:nomic-embed-text}") String modelName,
            EmbeddingModel embeddingModel) {
        this.modelName = modelName;
        this.embeddingModel = embeddingModel;
    }
    
    @Override
    public List<Double> embed(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }
        
        org.springframework.ai.embedding.EmbeddingRequest request = 
                new org.springframework.ai.embedding.EmbeddingRequest(List.of(text), null);
        var response = embeddingModel.call(request);
        List<Double> result = new ArrayList<>();
        for (float f : response.getResult().getOutput()) {
            result.add((double) f);
        }
        return result;
    }
    
    @Override
    public List<List<Double>> embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<List<Double>> embeddings = new ArrayList<>();
        for (String text : texts) {
            embeddings.add(embed(text));
        }
        return embeddings;
    }
    
    @Override
    public int getDimension() {
        // Most embedding models have 768 or 1024 dimensions
        // This should be configurable or detected from the model
        return 768; // Default, should be made configurable
    }
    
    @Override
    public String getModelName() {
        return modelName;
    }
    
}

