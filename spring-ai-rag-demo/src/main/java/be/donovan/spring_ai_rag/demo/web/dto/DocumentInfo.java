package be.donovan.spring_ai_rag.demo.web.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DocumentInfo {
    private String filename;
    private String documentType;
    private Instant uploadedAt;
    private int chunkCount;
    private String source;
}

