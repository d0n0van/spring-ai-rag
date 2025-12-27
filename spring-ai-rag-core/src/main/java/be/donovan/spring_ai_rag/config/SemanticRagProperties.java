package be.donovan.spring_ai_rag.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "spring.ai.rag")
public class SemanticRagProperties {
    
    private Embedding embedding = new Embedding();
    private Chunking chunking = new Chunking();
    private Reflection reflection = new Reflection();
    private Query query = new Query();
    private Search search = new Search();
    private Reranking reranking = new Reranking();
    private MultiHop multiHop = new MultiHop();
    private Citation citation = new Citation();
    private Confidence confidence = new Confidence();
    private Cache cache = new Cache();
    private Feedback feedback = new Feedback();
    
    @Data
    public static class Embedding {
        private String modelName = "nomic-embed-text";
    }
    
    @Data
    public static class Chunking {
        private double similarityThreshold = 0.75;
        private int minChunkSize = 2;
        private int maxChunkSize = 10;
        private boolean structureAware = true;
        private String structurePriority = "STRUCTURE_FIRST"; // STRUCTURE_FIRST or SEMANTIC_FIRST
        private boolean respectHeadings = true;
        private boolean respectTables = true;
        private boolean respectParagraphs = true;
    }
    
    @Data
    public static class Reflection {
        private Grading grading = new Grading();
        private RetrievalDecision retrievalDecision = new RetrievalDecision();
        private SelfCorrection selfCorrection = new SelfCorrection();
        
        @Data
        public static class Grading {
            private boolean enabled = true;
            private double minScore = 0.6;
        }
        
        @Data
        public static class RetrievalDecision {
            private boolean enabled = true;
        }
        
        @Data
        public static class SelfCorrection {
            private boolean enabled = true;
            private int maxRetries = 2;
            private double errorThreshold = 0.7;
        }
    }
    
    @Data
    public static class Query {
        private Understanding understanding = new Understanding();
        private Rewriting rewriting = new Rewriting();
        
        @Data
        public static class Understanding {
            private boolean enabled = true;
        }
        
        @Data
        public static class Rewriting {
            private boolean enabled = true;
        }
    }
    
    @Data
    public static class Search {
        private Hybrid hybrid = new Hybrid();
        
        @Data
        public static class Hybrid {
            private boolean enabled = true;
            private double semanticWeight = 0.7;
            private double keywordWeight = 0.3;
        }
    }
    
    @Data
    public static class Reranking {
        private boolean enabled = true;
        private int depth = 20;
        private String method = "CROSS_ENCODER"; // CROSS_ENCODER or LLM
    }
    
    @Data
    public static class MultiHop {
        private boolean enabled = true;
        private int maxHops = 3;
    }
    
    @Data
    public static class Citation {
        private boolean enabled = true;
        private boolean includePageNumbers = true;
    }
    
    @Data
    public static class Confidence {
        private boolean enabled = true;
    }
    
    @Data
    public static class Cache {
        private boolean enabled = true;
        private int embeddingCacheSize = 1000;
        private int queryCacheSize = 500;
    }
    
    @Data
    public static class Feedback {
        private boolean enabled = true;
    }
}

