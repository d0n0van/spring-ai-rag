package be.donovan.spring_ai_rag.chunking;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import be.donovan.spring_ai_rag.model.StructuralElement;
import be.donovan.spring_ai_rag.util.SimilarityCalculator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StructureAwareChunkingStrategy implements ChunkingStrategy {
    
    private final SimilarityCalculator similarityCalculator;
    
    public StructureAwareChunkingStrategy(SimilarityCalculator similarityCalculator) {
        this.similarityCalculator = similarityCalculator;
    }
    
    @Override
    public List<SemanticParagraph> chunk(
            String text,
            DocumentStructure structure,
            List<String> sentences,
            List<List<Double>> sentenceEmbeddings,
            ChunkingConfig config) {
        
        if (structure == null || structure.getHeadings().isEmpty()) {
            // Fall back to semantic-only chunking
            return semanticChunking(sentences, sentenceEmbeddings, config);
        }
        
        // Structure-first mode: chunk within structural boundaries
        List<SemanticParagraph> chunks = new ArrayList<>();
        List<StructuralElement> allElements = new ArrayList<>();
        
        if (structure.getHeadings() != null) {
            allElements.addAll(structure.getHeadings());
        }
        if (structure.getTables() != null) {
            allElements.addAll(structure.getTables());
        }
        if (structure.getParagraphs() != null) {
            allElements.addAll(structure.getParagraphs());
        }
        
        // Sort elements by position
        allElements.sort((e1, e2) -> Integer.compare(e1.getStartPosition(), e2.getStartPosition()));
        
        int currentSentenceIndex = 0;
        int chunkPosition = 0;
        
        for (StructuralElement element : allElements) {
            // Find sentences within this structural element
            List<String> elementSentences = new ArrayList<>();
            List<List<Double>> elementEmbeddings = new ArrayList<>();
            List<Integer> sentenceIndices = new ArrayList<>();
            
            while (currentSentenceIndex < sentences.size()) {
                // Approximate sentence position in text (simplified)
                int sentenceStart = text.indexOf(sentences.get(currentSentenceIndex));
                
                if (sentenceStart >= element.getStartPosition() && 
                    sentenceStart < element.getEndPosition()) {
                    elementSentences.add(sentences.get(currentSentenceIndex));
                    elementEmbeddings.add(sentenceEmbeddings.get(currentSentenceIndex));
                    sentenceIndices.add(currentSentenceIndex);
                    currentSentenceIndex++;
                } else if (sentenceStart >= element.getEndPosition()) {
                    break;
                } else {
                    currentSentenceIndex++;
                }
            }
            
            // Chunk within this structural element
            if (!elementSentences.isEmpty()) {
                if (element.getType() == StructuralElement.Type.TABLE && config.respectTables()) {
                    // Tables are kept as single chunks
                    String tableContent = String.join(" ", elementSentences);
                    SemanticParagraph chunk = SemanticParagraph.builder()
                            .content(tableContent)
                            .position(chunkPosition++)
                            .startCharIndex(element.getStartPosition())
                            .endCharIndex(element.getEndPosition())
                            .structuralContext(SemanticParagraph.StructuralContext.builder()
                                    .tableContext(element.getContent())
                                    .build())
                            .build();
                    chunks.add(chunk);
                } else {
                    // Apply semantic chunking within the structural element
                    List<SemanticParagraph> elementChunks = semanticChunking(
                            elementSentences, elementEmbeddings, config);
                    for (SemanticParagraph chunk : elementChunks) {
                        SemanticParagraph.StructuralContext.StructuralContextBuilder contextBuilder = 
                                SemanticParagraph.StructuralContext.builder();
                        
                        if (element.getType() == StructuralElement.Type.HEADING) {
                            contextBuilder.parentHeading(element.getContent());
                        }
                        
                        SemanticParagraph updatedChunk = SemanticParagraph.builder()
                                .content(chunk.getContent())
                                .position(chunkPosition++)
                                .startCharIndex(element.getStartPosition())
                                .endCharIndex(element.getEndPosition())
                                .structuralContext(contextBuilder.build())
                                .build();
                        chunks.add(updatedChunk);
                    }
                }
            }
        }
        
        // Handle remaining sentences not in any structural element
        if (currentSentenceIndex < sentences.size()) {
            List<String> remainingSentences = sentences.subList(currentSentenceIndex, sentences.size());
            List<List<Double>> remainingEmbeddings = sentenceEmbeddings.subList(
                    currentSentenceIndex, sentenceEmbeddings.size());
            List<SemanticParagraph> remainingChunks = semanticChunking(
                    remainingSentences, remainingEmbeddings, config);
            chunks.addAll(remainingChunks);
        }
        
        return chunks;
    }
    
    private List<SemanticParagraph> semanticChunking(
            List<String> sentences,
            List<List<Double>> embeddings,
            ChunkingConfig config) {
        
        if (sentences.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<SemanticParagraph> chunks = new ArrayList<>();
        List<String> currentChunkSentences = new ArrayList<>();
        List<List<Double>> currentChunkEmbeddings = new ArrayList<>();
        
        for (int i = 0; i < sentences.size(); i++) {
            String sentence = sentences.get(i);
            List<Double> embedding = embeddings.get(i);
            
            if (currentChunkSentences.isEmpty()) {
                // Start new chunk
                currentChunkSentences.add(sentence);
                currentChunkEmbeddings.add(embedding);
            } else {
                // Calculate similarity with previous sentence
                double similarity = similarityCalculator.cosineSimilarity(
                        currentChunkEmbeddings.get(currentChunkEmbeddings.size() - 1),
                        embedding);
                
                if (similarity >= config.similarityThreshold() && 
                    currentChunkSentences.size() < config.maxChunkSize()) {
                    // Add to current chunk
                    currentChunkSentences.add(sentence);
                    currentChunkEmbeddings.add(embedding);
                } else {
                    // Finalize current chunk if it meets minimum size
                    if (currentChunkSentences.size() >= config.minChunkSize()) {
                        chunks.add(createChunk(currentChunkSentences, chunks.size()));
                    }
                    
                    // Start new chunk
                    currentChunkSentences = new ArrayList<>();
                    currentChunkEmbeddings = new ArrayList<>();
                    currentChunkSentences.add(sentence);
                    currentChunkEmbeddings.add(embedding);
                }
            }
        }
        
        // Add final chunk
        if (!currentChunkSentences.isEmpty() && 
            currentChunkSentences.size() >= config.minChunkSize()) {
            chunks.add(createChunk(currentChunkSentences, chunks.size()));
        }
        
        return chunks;
    }
    
    private SemanticParagraph createChunk(List<String> sentences, int position) {
        String content = String.join(" ", sentences);
        return SemanticParagraph.builder()
                .content(content)
                .position(position)
                .build();
    }
}

