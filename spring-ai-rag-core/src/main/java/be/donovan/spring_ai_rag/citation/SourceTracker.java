package be.donovan.spring_ai_rag.citation;

import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SourceTracker {
    
    private final Map<String, List<SemanticParagraph>> sourceMap = new HashMap<>();
    
    public void track(String responseId, List<SemanticParagraph> sources) {
        sourceMap.put(responseId, new ArrayList<>(sources));
    }
    
    public List<SemanticParagraph> getSources(String responseId) {
        return sourceMap.getOrDefault(responseId, List.of());
    }
    
    public void clear(String responseId) {
        sourceMap.remove(responseId);
    }
}

