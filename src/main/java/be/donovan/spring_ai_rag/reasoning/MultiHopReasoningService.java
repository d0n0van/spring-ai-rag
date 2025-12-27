package be.donovan.spring_ai_rag.reasoning;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import be.donovan.spring_ai_rag.search.HybridSearchService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MultiHopReasoningService {
    
    private final HybridSearchService hybridSearchService;
    private final SemanticRagProperties properties;
    
    public MultiHopReasoningService(
            HybridSearchService hybridSearchService,
            SemanticRagProperties properties) {
        this.hybridSearchService = hybridSearchService;
        this.properties = properties;
    }
    
    public List<SemanticParagraph> reason(String query) {
        if (!properties.getMultiHop().isEnabled()) {
            return hybridSearchService.hybridSearch(query, 10);
        }
        
        int maxHops = properties.getMultiHop().getMaxHops();
        Set<String> seenContent = new HashSet<>();
        List<SemanticParagraph> allResults = new ArrayList<>();
        
        // Initial search
        List<SemanticParagraph> currentResults = hybridSearchService.hybridSearch(query, 10);
        allResults.addAll(currentResults);
        currentResults.forEach(r -> seenContent.add(r.getContent()));
        
        // Follow-up searches
        for (int hop = 1; hop < maxHops; hop++) {
            // Extract entities/concepts from current results for follow-up query
            String followUpQuery = generateFollowUpQuery(query, currentResults);
            List<SemanticParagraph> followUpResults = hybridSearchService.hybridSearch(followUpQuery, 5);
            
            // Add new results
            for (SemanticParagraph result : followUpResults) {
                if (!seenContent.contains(result.getContent())) {
                    allResults.add(result);
                    seenContent.add(result.getContent());
                }
            }
            
            currentResults = followUpResults;
        }
        
        return allResults;
    }
    
    private String generateFollowUpQuery(String originalQuery, List<SemanticParagraph> currentResults) {
        // Simple: combine original query with key terms from results
        StringBuilder followUp = new StringBuilder(originalQuery);
        followUp.append(" related information");
        return followUp.toString();
    }
}

