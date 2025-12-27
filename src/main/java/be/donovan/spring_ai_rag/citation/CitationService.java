package be.donovan.spring_ai_rag.citation;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CitationService {
    
    private final SemanticRagProperties properties;
    
    public CitationService(SemanticRagProperties properties) {
        this.properties = properties;
    }
    
    public List<Citation> generateCitations(String response, List<SemanticParagraph> sources) {
        if (!properties.getCitation().isEnabled()) {
            return List.of();
        }
        
        List<Citation> citations = new ArrayList<>();
        for (int i = 0; i < sources.size(); i++) {
            SemanticParagraph source = sources.get(i);
            Citation citation = Citation.builder()
                    .source(source.getMetadata() != null ? 
                            source.getMetadata().getSource() : "Unknown")
                    .position(i + 1)
                    .content(source.getContent().substring(0, 
                            Math.min(100, source.getContent().length())))
                    .build();
            citations.add(citation);
        }
        return citations;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class Citation {
        private String source;
        private int position;
        private String content;
        private Integer pageNumber;
    }
}

