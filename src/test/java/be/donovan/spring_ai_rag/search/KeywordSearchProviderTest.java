package be.donovan.spring_ai_rag.search;

import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordSearchProviderTest {
    
    @Mock
    private VectorStore vectorStore;
    
    private KeywordSearchProvider provider;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        provider = new KeywordSearchProvider(vectorStore);
    }
    
    @Test
    void testSearchReturnsList() {
        List<SemanticParagraph> results = provider.search("test query", 10);
        
        assertThat(results).isNotNull();
    }
    
    @Test
    void testSearchWithEmptyQuery() {
        List<SemanticParagraph> results = provider.search("", 10);
        
        assertThat(results).isNotNull();
    }
    
    @Test
    void testSearchRespectsTopK() {
        List<SemanticParagraph> results = provider.search("test query", 5);
        
        assertThat(results.size()).isLessThanOrEqualTo(5);
    }
}

