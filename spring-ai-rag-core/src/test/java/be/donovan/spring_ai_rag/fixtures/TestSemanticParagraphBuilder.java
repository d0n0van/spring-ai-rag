package be.donovan.spring_ai_rag.fixtures;

import be.donovan.spring_ai_rag.model.DocumentMetadata;
import be.donovan.spring_ai_rag.model.SemanticParagraph;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TestSemanticParagraphBuilder {
    
    private String content = "";
    private DocumentMetadata metadata;
    private List<Double> embedding = new ArrayList<>();
    private int position = 0;
    
    public static TestSemanticParagraphBuilder builder() {
        return new TestSemanticParagraphBuilder();
    }
    
    public TestSemanticParagraphBuilder content(String content) {
        this.content = content;
        return this;
    }
    
    public TestSemanticParagraphBuilder metadata(String source) {
        this.metadata = DocumentMetadata.builder()
                .source(source)
                .timestamp(Instant.now())
                .build();
        return this;
    }
    
    public TestSemanticParagraphBuilder embedding(List<Double> embedding) {
        this.embedding = new ArrayList<>(embedding);
        return this;
    }
    
    public TestSemanticParagraphBuilder position(int position) {
        this.position = position;
        return this;
    }
    
    public SemanticParagraph build() {
        if (metadata == null) {
            metadata = DocumentMetadata.builder()
                    .source("test.txt")
                    .timestamp(Instant.now())
                    .build();
        }
        
        return SemanticParagraph.builder()
                .content(content)
                .metadata(metadata)
                .embedding(embedding)
                .position(position)
                .build();
    }
}

