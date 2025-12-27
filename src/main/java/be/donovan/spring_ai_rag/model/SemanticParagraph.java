package be.donovan.spring_ai_rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SemanticParagraph {
    private String content;
    private DocumentMetadata metadata;
    private List<Double> embedding;
    private StructuralContext structuralContext;
    private int position; // Position in document
    private int startCharIndex;
    private int endCharIndex;
    
    @Data
    @Builder
    public static class StructuralContext {
        private String parentHeading;
        private String tableContext;
        private Integer paragraphIndex;
        private List<String> headingPath; // Full path from root heading
    }
}

