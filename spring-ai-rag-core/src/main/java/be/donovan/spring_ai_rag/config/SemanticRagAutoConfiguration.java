package be.donovan.spring_ai_rag.config;

import be.donovan.spring_ai_rag.chunking.SemanticChunkingService;
import be.donovan.spring_ai_rag.chunking.StructureAwareChunkingStrategy;
import be.donovan.spring_ai_rag.document.DocumentProcessingService;
import be.donovan.spring_ai_rag.document.factory.DocumentParserFactory;
import be.donovan.spring_ai_rag.document.parser.MarkdownDocumentParser;
import be.donovan.spring_ai_rag.document.parser.PdfDocumentParser;
import be.donovan.spring_ai_rag.document.parser.TextDocumentParser;
import be.donovan.spring_ai_rag.embedding.EmbeddingProvider;
import be.donovan.spring_ai_rag.embedding.EmbeddingService;
import be.donovan.spring_ai_rag.embedding.OllamaEmbeddingProvider;
import be.donovan.spring_ai_rag.pipeline.RagPipelineService;
import be.donovan.spring_ai_rag.reflection.DocumentGradingService;
import be.donovan.spring_ai_rag.reflection.RetrievalDecisionService;
import be.donovan.spring_ai_rag.reflection.SelfCorrectionService;
import be.donovan.spring_ai_rag.util.SentenceSplitter;
import be.donovan.spring_ai_rag.util.SimilarityCalculator;
import be.donovan.spring_ai_rag.util.StructureParser;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

@AutoConfiguration
@EnableConfigurationProperties(SemanticRagProperties.class)
public class SemanticRagAutoConfiguration {
    
    // Document Parsers
    @Bean
    @ConditionalOnMissingBean
    public TextDocumentParser textDocumentParser() {
        return new TextDocumentParser();
    }
    
    @Bean
    @ConditionalOnMissingBean
    public PdfDocumentParser pdfDocumentParser() {
        return new PdfDocumentParser();
    }
    
    @Bean
    @ConditionalOnMissingBean
    public MarkdownDocumentParser markdownDocumentParser() {
        return new MarkdownDocumentParser();
    }
    
    @Bean
    @ConditionalOnMissingBean
    public DocumentParserFactory documentParserFactory(
            TextDocumentParser textParser,
            PdfDocumentParser pdfParser,
            MarkdownDocumentParser markdownParser) {
        return new DocumentParserFactory(textParser, pdfParser, markdownParser);
    }
    
    // Utilities
    @Bean
    @ConditionalOnMissingBean
    public SentenceSplitter sentenceSplitter() {
        return new SentenceSplitter();
    }
    
    @Bean
    @ConditionalOnMissingBean
    public SimilarityCalculator similarityCalculator() {
        return new SimilarityCalculator();
    }
    
    @Bean
    @ConditionalOnMissingBean
    public StructureParser structureParser() {
        return new StructureParser();
    }
    
    // Embedding
    @Bean
    @ConditionalOnMissingBean
    public EmbeddingProvider embeddingProvider(
            SemanticRagProperties properties,
            EmbeddingModel embeddingModel) {
        return new OllamaEmbeddingProvider(
                properties.getEmbedding().getModelName(),
                embeddingModel);
    }
    
    @Bean
    @ConditionalOnMissingBean
    public EmbeddingService embeddingService(EmbeddingProvider embeddingProvider) {
        return new EmbeddingService(embeddingProvider);
    }
    
    // Chunking
    @Bean
    @ConditionalOnMissingBean
    public StructureAwareChunkingStrategy structureAwareChunkingStrategy(
            SimilarityCalculator similarityCalculator) {
        return new StructureAwareChunkingStrategy(similarityCalculator);
    }
    
    @Bean
    @ConditionalOnMissingBean
    public SemanticChunkingService semanticChunkingService(
            SentenceSplitter sentenceSplitter,
            EmbeddingService embeddingService,
            StructureAwareChunkingStrategy chunkingStrategy,
            SemanticRagProperties properties) {
        return new SemanticChunkingService(
                sentenceSplitter,
                embeddingService,
                chunkingStrategy,
                properties);
    }
    
    // Document Processing
    @Bean
    @ConditionalOnMissingBean
    public DocumentProcessingService documentProcessingService(
            DocumentParserFactory parserFactory,
            StructureParser structureParser) {
        return new DocumentProcessingService(parserFactory, structureParser);
    }
    
    // Reflection Services (conditionally enabled)
    @Bean
    @ConditionalOnMissingBean
    @Conditional(ReflectionEnabledCondition.class)
    public RetrievalDecisionService retrievalDecisionService(
            ChatModel chatModel,
            SemanticRagProperties properties) {
        return new RetrievalDecisionService(chatModel, properties);
    }
    
    @Bean
    @ConditionalOnMissingBean
    @Conditional(ReflectionEnabledCondition.class)
    public DocumentGradingService documentGradingService(
            ChatModel chatModel,
            SemanticRagProperties properties) {
        return new DocumentGradingService(chatModel, properties);
    }
    
    @Bean
    @ConditionalOnMissingBean
    @Conditional(ReflectionEnabledCondition.class)
    public SelfCorrectionService selfCorrectionService(
            ChatModel chatModel,
            SemanticRagProperties properties) {
        return new SelfCorrectionService(chatModel, properties);
    }
    
    // Pipeline
    @Bean
    @ConditionalOnMissingBean
    public RagPipelineService ragPipelineService(
            DocumentProcessingService documentProcessingService,
            SemanticChunkingService chunkingService,
            EmbeddingService embeddingService,
            org.springframework.ai.vectorstore.VectorStore vectorStore,
            ChatModel chatModel,
            RetrievalDecisionService retrievalDecisionService,
            DocumentGradingService documentGradingService,
            SelfCorrectionService selfCorrectionService) {
        return new RagPipelineService(
                documentProcessingService,
                chunkingService,
                embeddingService,
                vectorStore,
                chatModel,
                retrievalDecisionService,
                documentGradingService,
                selfCorrectionService);
    }
    
    // Condition to check if reflection is enabled
    static class ReflectionEnabledCondition implements org.springframework.context.annotation.Condition {
        @Override
        public boolean matches(org.springframework.context.annotation.ConditionContext context,
                             org.springframework.core.type.AnnotatedTypeMetadata metadata) {
            // Always enable reflection services - they check internally if they should run
            return true;
        }
    }
}

