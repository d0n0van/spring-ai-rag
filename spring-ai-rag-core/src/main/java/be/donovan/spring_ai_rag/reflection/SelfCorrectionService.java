package be.donovan.spring_ai_rag.reflection;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import be.donovan.spring_ai_rag.model.CorrectionResult;
import be.donovan.spring_ai_rag.model.SemanticParagraph;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SelfCorrectionService {
    
    private final ChatModel chatModel;
    private final SemanticRagProperties properties;
    
    public SelfCorrectionService(ChatModel chatModel, SemanticRagProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
    }
    
    /**
     * Validates a response and detects errors
     */
    public CorrectionResult validateResponse(
            String query,
            String response,
            List<SemanticParagraph> context) {
        
        if (!properties.getReflection().getSelfCorrection().isEnabled()) {
            return CorrectionResult.builder()
                    .needsCorrection(false)
                    .confidence(1.0)
                    .build();
        }
        
        String contextText = context.stream()
                .map(SemanticParagraph::getContent)
                .collect(Collectors.joining("\n\n"));
        
        String promptTemplate = """
            Validate the following response to ensure it is accurate and complete.
            
            Query: {query}
            
            Context (retrieved documents):
            {context}
            
            Response to validate:
            {response}
            
            Check for:
            1. Hallucinations: Information not present in the context
            2. Incomplete answers: Missing important information
            3. Inconsistencies: Contradictory information
            4. Factual errors: Incorrect facts
            
            Provide:
            - Needs Correction: true or false
            - Error Type: HALLUCINATION, INCOMPLETE, INCONSISTENT, FACTUAL_ERROR, or NONE
            - Confidence: 0.0-1.0
            - Suggested Improvements: List of improvements
            
            Format:
            Needs Correction: <true/false>
            Error Type: <type>
            Confidence: <score>
            Suggested Improvements:
            <list>
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of(
                "query", query,
                "context", contextText,
                "response", response
        ));
        
        var chatResponse = chatModel.call(prompt);
        String validationResponse = chatResponse.getResult().getOutput().toString();
        
        return parseCorrectionResponse(validationResponse);
    }
    
    /**
     * Checks if retry is needed based on correction result
     */
    public boolean needsRetry(CorrectionResult result) {
        if (!result.isNeedsCorrection()) {
            return false;
        }
        
        return result.getConfidence() >= properties.getReflection().getSelfCorrection().getErrorThreshold();
    }
    
    private CorrectionResult parseCorrectionResponse(String response) {
        boolean needsCorrection = extractBoolean(response, "Needs Correction:");
        CorrectionResult.ErrorType errorType = extractErrorType(response);
        double confidence = extractConfidence(response);
        List<String> improvements = extractImprovements(response);
        
        return CorrectionResult.builder()
                .needsCorrection(needsCorrection)
                .errorType(errorType)
                .confidence(confidence)
                .suggestedImprovements(improvements)
                .analysis(response)
                .build();
    }
    
    private boolean extractBoolean(String response, String label) {
        String upper = response.toUpperCase();
        int index = upper.indexOf(label.toUpperCase());
        if (index == -1) {
            return false;
        }
        
        String substring = response.substring(index + label.length()).trim();
        return substring.toLowerCase().startsWith("true");
    }
    
    private CorrectionResult.ErrorType extractErrorType(String response) {
        String upper = response.toUpperCase();
        if (upper.contains("HALLUCINATION")) {
            return CorrectionResult.ErrorType.HALLUCINATION;
        } else if (upper.contains("INCOMPLETE")) {
            return CorrectionResult.ErrorType.INCOMPLETE;
        } else if (upper.contains("INCONSISTENT")) {
            return CorrectionResult.ErrorType.INCONSISTENT;
        } else if (upper.contains("FACTUAL_ERROR") || upper.contains("FACTUAL")) {
            return CorrectionResult.ErrorType.FACTUAL_ERROR;
        }
        return CorrectionResult.ErrorType.INCOMPLETE; // Default
    }
    
    private double extractConfidence(String response) {
        int index = response.indexOf("Confidence:");
        if (index == -1) {
            return 0.7;
        }
        
        String substring = response.substring(index + "Confidence:".length()).trim();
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
            return 0.7;
        }
    }
    
    private List<String> extractImprovements(String response) {
        int index = response.indexOf("Suggested Improvements:");
        if (index == -1) {
            return List.of();
        }
        
        String improvementsText = response.substring(index + "Suggested Improvements:".length()).trim();
        // Simple parsing - split by lines
        return improvementsText.lines()
                .filter(line -> !line.trim().isEmpty())
                .map(String::trim)
                .filter(line -> !line.startsWith("-") && !line.startsWith("*"))
                .toList();
    }
}

