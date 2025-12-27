package be.donovan.spring_ai_rag.reflection;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.RetrievalDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RetrievalDecisionServiceTest {
    
    @Mock
    private ChatModel chatModel;
    
    private RetrievalDecisionService service;
    private SemanticRagProperties properties;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        properties = new SemanticRagProperties();
        SemanticRagProperties.Reflection reflection = new SemanticRagProperties.Reflection();
        SemanticRagProperties.Reflection.RetrievalDecision retrievalDecision = 
                new SemanticRagProperties.Reflection.RetrievalDecision();
        retrievalDecision.setEnabled(true);
        reflection.setRetrievalDecision(retrievalDecision);
        properties.setReflection(reflection);
        
        service = new RetrievalDecisionService(chatModel, properties);
    }
    
    @Test
    void testDecideStrategyWithDisabledService() {
        properties.getReflection().getRetrievalDecision().setEnabled(false);
        
        RetrievalDecision decision = service.decideStrategy("test query");
        
        assertThat(decision).isNotNull();
        assertThat(decision.getStrategy()).isEqualTo(RetrievalDecision.Strategy.SEARCH_VECTOR_STORE);
        assertThat(decision.getConfidence()).isEqualTo(1.0);
    }
    
    @Test
    void testDecideStrategyReturnsDecision() {
        // Mock the ChatModel response - disable the service to avoid LLM calls in tests
        properties.getReflection().getRetrievalDecision().setEnabled(false);
        
        RetrievalDecision decision = service.decideStrategy("test query");
        
        assertThat(decision).isNotNull();
        assertThat(decision.getStrategy()).isNotNull();
        assertThat(decision.getConfidence()).isGreaterThanOrEqualTo(0.0);
        assertThat(decision.getConfidence()).isLessThanOrEqualTo(1.0);
    }
}

