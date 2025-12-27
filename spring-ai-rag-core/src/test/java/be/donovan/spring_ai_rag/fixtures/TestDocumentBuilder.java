package be.donovan.spring_ai_rag.fixtures;

import be.donovan.spring_ai_rag.model.DocumentMetadata;
import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TestDocumentBuilder {
    
    private String text = "";
    private DocumentMetadata metadata;
    private DocumentStructure structure;
    private List<StructuralElement> elements = new ArrayList<>();
    
    public static TestDocumentBuilder builder() {
        return new TestDocumentBuilder();
    }
    
    public TestDocumentBuilder text(String text) {
        this.text = text;
        return this;
    }
    
    public TestDocumentBuilder metadata(String source, String type) {
        this.metadata = DocumentMetadata.builder()
                .source(source)
                .documentType(type)
                .timestamp(Instant.now())
                .build();
        return this;
    }
    
    public TestDocumentBuilder addHeading(String content, int level, int start, int end) {
        elements.add(StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content(content)
                .level(level)
                .startPosition(start)
                .endPosition(end)
                .build());
        return this;
    }
    
    public TestDocumentBuilder addParagraph(String content, int start, int end) {
        elements.add(StructuralElement.builder()
                .type(StructuralElement.Type.PARAGRAPH)
                .content(content)
                .startPosition(start)
                .endPosition(end)
                .build());
        return this;
    }
    
    public TestDocument build() {
        if (metadata == null) {
            metadata = DocumentMetadata.builder()
                    .source("test.txt")
                    .documentType("Text")
                    .timestamp(Instant.now())
                    .build();
        }
        
        if (structure == null) {
            structure = DocumentStructure.builder()
                    .headings(elements.stream()
                            .filter(e -> e.getType() == StructuralElement.Type.HEADING)
                            .toList())
                    .paragraphs(elements.stream()
                            .filter(e -> e.getType() == StructuralElement.Type.PARAGRAPH)
                            .toList())
                    .build();
        }
        
        return new TestDocument(text, metadata, structure, elements);
    }
    
    public record TestDocument(
            String text,
            DocumentMetadata metadata,
            DocumentStructure structure,
            List<StructuralElement> elements
    ) {}
}

