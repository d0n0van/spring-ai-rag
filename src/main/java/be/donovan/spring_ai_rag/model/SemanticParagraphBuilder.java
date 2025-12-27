package be.donovan.spring_ai_rag.model;

import java.util.List;

public class SemanticParagraphBuilder {
    private String content;
    private DocumentMetadata metadata;
    private List<Double> embedding;
    private SemanticParagraph.StructuralContext structuralContext;
    private int position;
    private int startCharIndex;
    private int endCharIndex;
    
    public static SemanticParagraphBuilder builder() {
        return new SemanticParagraphBuilder();
    }
    
    public SemanticParagraphBuilder content(String content) {
        this.content = content;
        return this;
    }
    
    public SemanticParagraphBuilder metadata(DocumentMetadata metadata) {
        this.metadata = metadata;
        return this;
    }
    
    public SemanticParagraphBuilder embedding(List<Double> embedding) {
        this.embedding = embedding;
        return this;
    }
    
    public SemanticParagraphBuilder structuralContext(SemanticParagraph.StructuralContext structuralContext) {
        this.structuralContext = structuralContext;
        return this;
    }
    
    public SemanticParagraphBuilder position(int position) {
        this.position = position;
        return this;
    }
    
    public SemanticParagraphBuilder startCharIndex(int startCharIndex) {
        this.startCharIndex = startCharIndex;
        return this;
    }
    
    public SemanticParagraphBuilder endCharIndex(int endCharIndex) {
        this.endCharIndex = endCharIndex;
        return this;
    }
    
    public SemanticParagraph build() {
        return SemanticParagraph.builder()
                .content(content)
                .metadata(metadata)
                .embedding(embedding)
                .structuralContext(structuralContext)
                .position(position)
                .startCharIndex(startCharIndex)
                .endCharIndex(endCharIndex)
                .build();
    }
}

