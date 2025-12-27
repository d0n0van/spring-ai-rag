package be.donovan.spring_ai_rag.query;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.AssistantMessage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class QueryUnderstandingServiceTest {
    
    @Mock
    private ChatModel chatModel;
    
    @Mock
    private ChatResponse chatResponse;
    
    @Mock
    private Generation generation;
    
    private QueryUnderstandingService service;
    private SemanticRagProperties properties;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        properties = new SemanticRagProperties();
        SemanticRagProperties.Query query = new SemanticRagProperties.Query();
        SemanticRagProperties.Query.Understanding understanding = 
                new SemanticRagProperties.Query.Understanding();
        understanding.setEnabled(true);
        query.setUnderstanding(understanding);
        properties.setQuery(query);
        
        service = new QueryUnderstandingService(chatModel, properties);
    }
    
    @Test
    void testUnderstandQueryWithDisabledService() {
        properties.getQuery().getUnderstanding().setEnabled(false);
        
        QueryUnderstandingService.QueryIntent intent = service.understandQuery("test query");
        
        assertThat(intent).isNotNull();
        assertThat(intent.getOriginalQuery()).isEqualTo("test query");
        assertThat(intent.getIntentType()).isEqualTo("FACTUAL");
        assertThat(intent.getConfidence()).isEqualTo(1.0);
    }
    
    @Test
    void testUnderstandQueryReturnsIntent() {
        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);
        when(chatResponse.getResult()).thenReturn(generation);
        when(generation.getOutput()).thenReturn(new AssistantMessage("Intent Type: FACTUAL\nConfidence: 0.9"));
        
        QueryUnderstandingService.QueryIntent intent = service.understandQuery("test query");
        
        assertThat(intent).isNotNull();
        assertThat(intent.getOriginalQuery()).isEqualTo("test query");
    }
}

