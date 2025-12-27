package be.donovan.spring_ai_rag.embedding;

import be.donovan.spring_ai_rag.fixtures.MockEmbeddingProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EmbeddingServiceTest {
    
    @Test
    void testEmbedSingleText() {
        MockEmbeddingProvider provider = new MockEmbeddingProvider(768);
        EmbeddingService service = new EmbeddingService(provider);
        
        List<Double> embedding = service.embed("Test text");
        
        assertThat(embedding).hasSize(768);
        assertThat(embedding).allMatch(d -> d >= 0.0 && d <= 1.0);
    }
    
    @Test
    void testEmbedBatch() {
        MockEmbeddingProvider provider = new MockEmbeddingProvider(768);
        EmbeddingService service = new EmbeddingService(provider);
        
        List<String> texts = List.of("Text 1", "Text 2", "Text 3");
        List<List<Double>> embeddings = service.embedBatch(texts);
        
        assertThat(embeddings).hasSize(3);
        embeddings.forEach(embedding -> {
            assertThat(embedding).hasSize(768);
        });
    }
    
    @Test
    void testGetDimension() {
        MockEmbeddingProvider provider = new MockEmbeddingProvider(1024);
        EmbeddingService service = new EmbeddingService(provider);
        
        assertThat(service.getDimension()).isEqualTo(1024);
    }
    
    @Test
    void testGetModelName() {
        MockEmbeddingProvider provider = new MockEmbeddingProvider(768);
        EmbeddingService service = new EmbeddingService(provider);
        
        assertThat(service.getModelName()).isEqualTo("mock-embedding-model");
    }
    
    @Test
    void testEmbeddingConsistency() {
        MockEmbeddingProvider provider = new MockEmbeddingProvider(768);
        EmbeddingService service = new EmbeddingService(provider);
        
        String text = "Consistent text";
        List<Double> embedding1 = service.embed(text);
        List<Double> embedding2 = service.embed(text);
        
        // Mock provider should return same embedding for same text
        assertThat(embedding1).isEqualTo(embedding2);
    }
}

