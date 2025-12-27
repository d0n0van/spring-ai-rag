package be.donovan.spring_ai_rag.pipeline;

import be.donovan.spring_ai_rag.chunking.SemanticChunkingService;
import be.donovan.spring_ai_rag.document.DocumentProcessingService;
import be.donovan.spring_ai_rag.embedding.EmbeddingService;
import be.donovan.spring_ai_rag.model.*;
import be.donovan.spring_ai_rag.reflection.DocumentGradingService;
import be.donovan.spring_ai_rag.reflection.RetrievalDecisionService;
import be.donovan.spring_ai_rag.reflection.SelfCorrectionService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagPipelineService {
    
    private final DocumentProcessingService documentProcessingService;
    private final SemanticChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;
    private final ChatModel chatModel;
    private final RetrievalDecisionService retrievalDecisionService;
    private final DocumentGradingService documentGradingService;
    private final SelfCorrectionService selfCorrectionService;
    
    public RagPipelineService(
            DocumentProcessingService documentProcessingService,
            SemanticChunkingService chunkingService,
            EmbeddingService embeddingService,
            VectorStore vectorStore,
            ChatModel chatModel,
            RetrievalDecisionService retrievalDecisionService,
            DocumentGradingService documentGradingService,
            SelfCorrectionService selfCorrectionService) {
        this.documentProcessingService = documentProcessingService;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.vectorStore = vectorStore;
        this.chatModel = chatModel;
        this.retrievalDecisionService = retrievalDecisionService;
        this.documentGradingService = documentGradingService;
        this.selfCorrectionService = selfCorrectionService;
    }
    
    /**
     * Lists all unique documents that have been ingested
     */
    public List<DocumentMetadata> listDocuments() {
        // Use a very broad similarity search to get documents
        // This is a workaround since VectorStore doesn't have a direct "get all" method
        try {
            List<Double> queryEmbedding = embeddingService.embed("document");
            // Use a large topK to get many results
            // Note: This is a simplified approach - in production, you might want to
            // directly query MongoDB or maintain a separate document registry
            List<org.springframework.ai.document.Document> allDocs = new java.util.ArrayList<>();
            
            // Try to get documents using similarity search with a generic query
            // Spring AI VectorStore API may vary - this is a placeholder
            // For MongoDB vector store, you might need to query MongoDB directly
            
            // Extract unique sources
            Map<String, DocumentMetadata> uniqueDocs = new java.util.HashMap<>();
            for (org.springframework.ai.document.Document doc : allDocs) {
                if (doc.getMetadata() != null && doc.getMetadata().containsKey("source")) {
                    String source = doc.getMetadata().get("source").toString();
                    if (!uniqueDocs.containsKey(source)) {
                        // Parse metadata if available
                        String metadataStr = doc.getMetadata().getOrDefault("metadata", "").toString();
                        DocumentMetadata metadata = DocumentMetadata.builder()
                                .source(source)
                                .build();
                        uniqueDocs.put(source, metadata);
                    }
                }
            }
            
            return new java.util.ArrayList<>(uniqueDocs.values());
        } catch (Exception e) {
            // If similarity search fails, return empty list
            return List.of();
        }
    }
    
    /**
     * Ingests a document into the RAG system
     */
    public void ingestDocument(InputStream inputStream, String filename) {
        // 1. Parse document
        DocumentProcessingService.ProcessedDocument processed = 
                documentProcessingService.processDocument(inputStream, filename);
        
        // 2. Chunk into semantic paragraphs
        List<SemanticParagraph> chunks = chunkingService.chunk(
                processed.text(), 
                processed.structure()
        );
        
        // 3. Generate embeddings and store
        for (SemanticParagraph chunk : chunks) {
            List<Double> embedding = embeddingService.embed(chunk.getContent());
            chunk.setEmbedding(embedding);
            
            // Store in vector store
            org.springframework.ai.document.Document doc = 
                    new org.springframework.ai.document.Document(
                            chunk.getContent(),
                            Map.of(
                                    "source", processed.metadata().getSource(),
                                    "position", String.valueOf(chunk.getPosition()),
                                    "metadata", processed.metadata().toString()
                            )
                    );
            vectorStore.add(List.of(doc));
        }
    }
    
    /**
     * Queries the RAG system
     */
    public RAGResponse query(String query) {
        // 1. Retrieval decision
        RetrievalDecision decision = retrievalDecisionService.decideStrategy(query);
        
        if (decision.getStrategy() == RetrievalDecision.Strategy.USE_TRAINING_DATA) {
            // Use LLM training data only
            String response = generateResponse(query, List.of());
            return RAGResponse.builder()
                    .query(query)
                    .response(response)
                    .sources(List.of())
                    .retrievalDecision(decision)
                    .attempts(1)
                    .build();
        }
        
        // 2. Search vector store
        // TODO: Update based on actual Spring AI VectorStore API version
        // The API signature may vary - this is a placeholder implementation
        // In production, use: vectorStore.similaritySearch(SearchRequest) with proper query embedding
        List<org.springframework.ai.document.Document> retrievedDocs = List.of();
        // Example implementation (uncomment and adapt based on actual API):
        // List<Double> queryEmbedding = embeddingService.embed(query);
        // SearchRequest request = SearchRequest.builder().withTopK(10).build();
        // retrievedDocs = vectorStore.similaritySearch(request);
        
        // Convert to SemanticParagraph
        List<SemanticParagraph> retrievedChunks = new java.util.ArrayList<>();
        for (org.springframework.ai.document.Document doc : retrievedDocs) {
            // Access content from Document - use reflection or direct field access
            String content = extractDocumentContent(doc);
            String source = "unknown";
            if (doc.getMetadata() != null && doc.getMetadata().containsKey("source")) {
                source = doc.getMetadata().get("source").toString();
            }
            retrievedChunks.add(SemanticParagraph.builder()
                    .content(content != null ? content : "")
                    .metadata(DocumentMetadata.builder()
                            .source(source)
                            .build())
                    .build());
        }
        
        // 3. Grade documents
        List<DocumentGrade> grades = documentGradingService.gradeDocuments(retrievedChunks, query);
        List<SemanticParagraph> filteredChunks = documentGradingService.filterByThreshold(grades);
        
        // 4. Generate response with retry logic
        int maxRetries = 3;
        int attempt = 0;
        String response = null;
        CorrectionResult correctionResult = null;
        
        while (attempt < maxRetries) {
            response = generateResponse(query, filteredChunks);
            
            // 5. Self-correction
            correctionResult = selfCorrectionService.validateResponse(
                    query, response, filteredChunks);
            
            if (!selfCorrectionService.needsRetry(correctionResult)) {
                break;
            }
            
            attempt++;
            // Could refine query or expand context here
        }
        
        return RAGResponse.builder()
                .query(query)
                .response(response)
                .sources(filteredChunks)
                .retrievalDecision(decision)
                .correctionResult(correctionResult)
                .attempts(attempt + 1)
                .build();
    }
    
    private String generateResponse(String query, List<SemanticParagraph> context) {
        String contextText = context.stream()
                .map(SemanticParagraph::getContent)
                .collect(Collectors.joining("\n\n"));
        
        String promptTemplate = """
            Answer the following question based on the provided context.
            
            Context:
            {context}
            
            Question: {query}
            
            Provide a comprehensive answer based on the context. If the context doesn't contain enough information, say so.
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of(
                "query", query,
                "context", contextText.isEmpty() ? "No specific context provided." : contextText
        ));
        
        var response = chatModel.call(prompt);
        return response.getResult().getOutput().toString();
    }
    
    /**
     * Extracts content from Spring AI Document
     * Uses reflection to access content field/method
     */
    private String extractDocumentContent(org.springframework.ai.document.Document doc) {
        try {
            // Try to get content via reflection
            java.lang.reflect.Field contentField = doc.getClass().getDeclaredField("content");
            contentField.setAccessible(true);
            return (String) contentField.get(doc);
        } catch (Exception e) {
            // Fallback to toString
            return doc.toString();
        }
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RAGResponse {
        private String query;
        private String response;
        private List<SemanticParagraph> sources;
        private RetrievalDecision retrievalDecision;
        private CorrectionResult correctionResult;
        private int attempts;
    }
}

