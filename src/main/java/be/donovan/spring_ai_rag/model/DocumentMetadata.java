package be.donovan.spring_ai_rag.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DocumentMetadata {
    private String source;
    private String documentType;
    private Instant timestamp;
    private String author;
    private String title;
    private Long size;
    private String encoding;
}

