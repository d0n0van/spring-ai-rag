package be.donovan.spring_ai_rag.chunking;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.embedding.EmbeddingService;
import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import be.donovan.spring_ai_rag.util.SentenceSplitter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SemanticChunkingService {
    
    private final SentenceSplitter sentenceSplitter;
    private final EmbeddingService embeddingService;
    private final ChunkingStrategy chunkingStrategy;
    private final SemanticRagProperties properties;
    
    public SemanticChunkingService(
            SentenceSplitter sentenceSplitter,
            EmbeddingService embeddingService,
            StructureAwareChunkingStrategy chunkingStrategy,
            SemanticRagProperties properties) {
        this.sentenceSplitter = sentenceSplitter;
        this.embeddingService = embeddingService;
        this.chunkingStrategy = chunkingStrategy;
        this.properties = properties;
    }
    
    /**
     * Chunks text into semantic paragraphs
     */
    public List<SemanticParagraph> chunk(String text, DocumentStructure structure) {
        if (text == null || text.trim().isEmpty()) {
            return List.of();
        }
        
        // Split into sentences
        List<String> sentences = sentenceSplitter.split(text);
        if (sentences.isEmpty()) {
            return List.of();
        }
        
        // Generate embeddings for sentences
        List<List<Double>> sentenceEmbeddings = embeddingService.embedBatch(sentences);
        
        // Create chunking config from properties
        ChunkingStrategy.ChunkingConfig config = new ChunkingStrategy.ChunkingConfig(
                properties.getChunking().getSimilarityThreshold(),
                properties.getChunking().getMinChunkSize(),
                properties.getChunking().getMaxChunkSize(),
                properties.getChunking().isRespectHeadings(),
                properties.getChunking().isRespectTables(),
                properties.getChunking().isRespectParagraphs()
        );
        
        // Apply chunking strategy
        return chunkingStrategy.chunk(text, structure, sentences, sentenceEmbeddings, config);
    }
}

