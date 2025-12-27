package be.donovan.spring_ai_rag.reflection;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.DocumentGrade;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class DocumentGradingServiceTest {
    
    @Mock
    private ChatModel chatModel;
    
    @Mock
    private ChatResponse chatResponse;
    
    @Mock
    private Generation generation;
    
    private DocumentGradingService service;
    private SemanticRagProperties properties;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        properties = new SemanticRagProperties();
        SemanticRagProperties.Reflection reflection = new SemanticRagProperties.Reflection();
        SemanticRagProperties.Reflection.Grading grading = new SemanticRagProperties.Reflection.Grading();
        grading.setEnabled(true);
        grading.setMinScore(0.6);
        reflection.setGrading(grading);
        properties.setReflection(reflection);
        
        service = new DocumentGradingService(chatModel, properties);
    }
    
    @Test
    void testGradeDocumentsWithDisabledGrading() {
        properties.getReflection().getGrading().setEnabled(false);
        
        SemanticParagraph doc = SemanticParagraph.builder()
                .content("Test document")
                .build();
        
        List<DocumentGrade> grades = service.gradeDocuments(List.of(doc), "test query");
        
        assertThat(grades).hasSize(1);
        assertThat(grades.get(0).getOverallScore()).isEqualTo(1.0);
    }
    
    @Test
    void testFilterByThreshold() {
        SemanticParagraph doc1 = SemanticParagraph.builder().content("Doc 1").build();
        SemanticParagraph doc2 = SemanticParagraph.builder().content("Doc 2").build();
        
        DocumentGrade grade1 = DocumentGrade.builder()
                .document(doc1)
                .overallScore(0.8)
                .build();
        
        DocumentGrade grade2 = DocumentGrade.builder()
                .document(doc2)
                .overallScore(0.4)
                .build();
        
        List<SemanticParagraph> filtered = service.filterByThreshold(List.of(grade1, grade2));
        
        assertThat(filtered).hasSize(1);
        assertThat(filtered.get(0)).isEqualTo(doc1);
    }
}

