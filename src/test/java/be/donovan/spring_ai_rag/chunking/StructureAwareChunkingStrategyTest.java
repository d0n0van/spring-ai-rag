package be.donovan.spring_ai_rag.chunking;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import be.donovan.spring_ai_rag.model.StructuralElement;
import be.donovan.spring_ai_rag.util.SimilarityCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StructureAwareChunkingStrategyTest {
    
    private StructureAwareChunkingStrategy strategy;
    
    @BeforeEach
    void setUp() {
        SimilarityCalculator calculator = new SimilarityCalculator();
        strategy = new StructureAwareChunkingStrategy(calculator);
    }
    
    @Test
    void testChunkWithEmptyStructure() {
        String text = "This is sentence one. This is sentence two.";
        DocumentStructure structure = DocumentStructure.builder().build();
        List<String> sentences = List.of("This is sentence one.", "This is sentence two.");
        List<List<Double>> embeddings = List.of(
                List.of(0.1, 0.2, 0.3),
                List.of(0.2, 0.3, 0.4)
        );
        ChunkingStrategy.ChunkingConfig config = new ChunkingStrategy.ChunkingConfig(
                0.75, 2, 10, true, true, true);
        
        List<SemanticParagraph> chunks = strategy.chunk(text, structure, sentences, embeddings, config);
        
        assertThat(chunks).isNotNull();
    }
    
    @Test
    void testChunkWithStructure() {
        String text = "Heading\n\nThis is paragraph one. This is paragraph two.";
        StructuralElement heading = StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content("Heading")
                .level(1)
                .startPosition(0)
                .endPosition(7)
                .build();
        
        DocumentStructure structure = DocumentStructure.builder()
                .headings(List.of(heading))
                .build();
        
        List<String> sentences = List.of("This is paragraph one.", "This is paragraph two.");
        List<List<Double>> embeddings = List.of(
                List.of(0.1, 0.2, 0.3),
                List.of(0.2, 0.3, 0.4)
        );
        ChunkingStrategy.ChunkingConfig config = new ChunkingStrategy.ChunkingConfig(
                0.75, 2, 10, true, true, true);
        
        List<SemanticParagraph> chunks = strategy.chunk(text, structure, sentences, embeddings, config);
        
        assertThat(chunks).isNotNull();
    }
}

