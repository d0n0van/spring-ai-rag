package be.donovan.spring_ai_rag.feedback;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FeedbackService {
    
    private final Map<String, List<Feedback>> feedbackStore = new ConcurrentHashMap<>();
    private final SemanticRagProperties properties;
    
    public FeedbackService(SemanticRagProperties properties) {
        this.properties = properties;
    }
    
    public void recordFeedback(String queryId, Feedback feedback) {
        if (properties.getFeedback().isEnabled()) {
            feedbackStore.computeIfAbsent(queryId, k -> new ArrayList<>()).add(feedback);
        }
    }
    
    public List<Feedback> getFeedback(String queryId) {
        return feedbackStore.getOrDefault(queryId, List.of());
    }
    
    @lombok.Data
    @lombok.Builder
    public static class Feedback {
        private String queryId;
        private String query;
        private String response;
        private boolean positive;
        private String comment;
        private Date timestamp;
    }
}

