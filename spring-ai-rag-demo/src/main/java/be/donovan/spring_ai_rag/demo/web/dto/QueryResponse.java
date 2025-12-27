package be.donovan.spring_ai_rag.demo.web.dto;

import be.donovan.spring_ai_rag.model.CorrectionResult;
import be.donovan.spring_ai_rag.model.RetrievalDecision;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryResponse {
    private String query;
    private String response;
    private List<SourceInfo> sources;
    private RetrievalDecisionInfo retrievalDecision;
    private CorrectionResultInfo correctionResult;
    private int attempts;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceInfo {
        private String content;
        private String source;
        private int position;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RetrievalDecisionInfo {
        private String strategy;
        private double confidence;
        private String reasoning;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CorrectionResultInfo {
        private boolean needsCorrection;
        private String errorType;
        private double confidence;
        private List<String> suggestedImprovements;
        private String analysis;
    }
    
    public static QueryResponse fromRagResponse(be.donovan.spring_ai_rag.pipeline.RagPipelineService.RAGResponse ragResponse) {
        QueryResponseBuilder builder = QueryResponse.builder()
                .query(ragResponse.getQuery())
                .response(ragResponse.getResponse())
                .attempts(ragResponse.getAttempts());
        
        // Convert sources
        if (ragResponse.getSources() != null) {
            List<SourceInfo> sources = ragResponse.getSources().stream()
                    .map(sp -> SourceInfo.builder()
                            .content(sp.getContent())
                            .source(sp.getMetadata() != null ? sp.getMetadata().getSource() : "unknown")
                            .position(sp.getPosition())
                            .build())
                    .toList();
            builder.sources(sources);
        }
        
        // Convert retrieval decision
        if (ragResponse.getRetrievalDecision() != null) {
            RetrievalDecision rd = ragResponse.getRetrievalDecision();
            builder.retrievalDecision(RetrievalDecisionInfo.builder()
                    .strategy(rd.getStrategy() != null ? rd.getStrategy().name() : null)
                    .confidence(rd.getConfidence())
                    .reasoning(rd.getReasoning())
                    .build());
        }
        
        // Convert correction result
        if (ragResponse.getCorrectionResult() != null) {
            CorrectionResult cr = ragResponse.getCorrectionResult();
            builder.correctionResult(CorrectionResultInfo.builder()
                    .needsCorrection(cr.isNeedsCorrection())
                    .errorType(cr.getErrorType() != null ? cr.getErrorType().name() : null)
                    .confidence(cr.getConfidence())
                    .suggestedImprovements(cr.getSuggestedImprovements())
                    .analysis(cr.getAnalysis())
                    .build());
        }
        
        return builder.build();
    }
}

