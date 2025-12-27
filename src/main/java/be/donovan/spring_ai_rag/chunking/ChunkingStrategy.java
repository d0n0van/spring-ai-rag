package be.donovan.spring_ai_rag.chunking;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.SemanticParagraph;

import java.util.List;

public interface ChunkingStrategy {
    /**
     * Chunks text into semantic paragraphs
     * @param text The text to chunk
     * @param structure The document structure (can be null)
     * @param sentences List of sentences from the text
     * @param sentenceEmbeddings Embeddings for each sentence
     * @param config Chunking configuration
     * @return List of semantic paragraphs
     */
    List<SemanticParagraph> chunk(
            String text,
            DocumentStructure structure,
            List<String> sentences,
            List<List<Double>> sentenceEmbeddings,
            ChunkingConfig config
    );
    
    record ChunkingConfig(
            double similarityThreshold,
            int minChunkSize,
            int maxChunkSize,
            boolean respectHeadings,
            boolean respectTables,
            boolean respectParagraphs
    ) {}
}

