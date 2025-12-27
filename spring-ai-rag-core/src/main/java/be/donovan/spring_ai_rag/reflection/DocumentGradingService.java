package be.donovan.spring_ai_rag.reflection;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.DocumentGrade;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DocumentGradingService {
    
    private final ChatModel chatModel;
    private final SemanticRagProperties properties;
    
    public DocumentGradingService(ChatModel chatModel, SemanticRagProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
    }
    
    /**
     * Grades a list of retrieved documents for relevance and quality
     */
    public List<DocumentGrade> gradeDocuments(List<SemanticParagraph> documents, String query) {
        if (!properties.getReflection().getGrading().isEnabled()) {
            // If grading is disabled, return all documents with perfect scores
            return documents.stream()
                    .map(doc -> DocumentGrade.builder()
                            .document(doc)
                            .relevanceScore(1.0)
                            .completenessScore(1.0)
                            .overallScore(1.0)
                            .reasoning("Grading disabled")
                            .build())
                    .toList();
        }
        
        List<DocumentGrade> grades = new ArrayList<>();
        for (SemanticParagraph document : documents) {
            DocumentGrade grade = gradeDocument(document, query);
            grades.add(grade);
        }
        
        return grades;
    }
    
    /**
     * Grades a single document
     */
    public DocumentGrade gradeDocument(SemanticParagraph document, String query) {
        String promptTemplate = """
            Evaluate the following document for relevance to the query.
            
            Query: {query}
            
            Document: {document}
            
            Please provide:
            1. Relevance score (0.0-1.0): How relevant is this document to the query?
            2. Completeness score (0.0-1.0): How complete is the information in this document?
            3. Overall score (0.0-1.0): Combined score
            4. Reasoning: Brief explanation of your scores
            
            Format your response as:
            Relevance: <score>
            Completeness: <score>
            Overall: <score>
            Reasoning: <explanation>
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of(
                "query", query,
                "document", document.getContent()
        ));
        
        var chatResponse = chatModel.call(prompt);
        String response = chatResponse.getResult().getOutput().toString();
        
        // Parse the response (simplified - in production, use structured output)
        return parseGradingResponse(document, response);
    }
    
    /**
     * Filters documents by minimum score threshold
     */
    public List<SemanticParagraph> filterByThreshold(List<DocumentGrade> grades) {
        double minScore = properties.getReflection().getGrading().getMinScore();
        return grades.stream()
                .filter(grade -> grade.isAboveThreshold(minScore))
                .map(DocumentGrade::getDocument)
                .toList();
    }
    
    private DocumentGrade parseGradingResponse(SemanticParagraph document, String response) {
        // Simplified parsing - in production, use structured output or better parsing
        double relevanceScore = extractScore(response, "Relevance:");
        double completenessScore = extractScore(response, "Completeness:");
        double overallScore = extractScore(response, "Overall:");
        
        if (overallScore == 0.0) {
            // Fallback: calculate from relevance and completeness
            overallScore = (relevanceScore + completenessScore) / 2.0;
        }
        
        String reasoning = extractReasoning(response);
        
        return DocumentGrade.builder()
                .document(document)
                .relevanceScore(relevanceScore)
                .completenessScore(completenessScore)
                .overallScore(overallScore)
                .reasoning(reasoning)
                .build();
    }
    
    private double extractScore(String response, String label) {
        int index = response.indexOf(label);
        if (index == -1) {
            return 0.5; // Default score
        }
        
        String substring = response.substring(index + label.length()).trim();
        // Extract first number
        StringBuilder number = new StringBuilder();
        for (char c : substring.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else if (number.length() > 0) {
                break;
            }
        }
        
        try {
            return Double.parseDouble(number.toString());
        } catch (NumberFormatException e) {
            return 0.5;
        }
    }
    
    private String extractReasoning(String response) {
        int index = response.indexOf("Reasoning:");
        if (index == -1) {
            return "No reasoning provided";
        }
        return response.substring(index + "Reasoning:".length()).trim();
    }
}

