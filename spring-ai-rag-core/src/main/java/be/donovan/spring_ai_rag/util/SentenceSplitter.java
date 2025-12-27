package be.donovan.spring_ai_rag.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class SentenceSplitter {
    
    // Pattern to match sentence endings: . ! ? followed by space and capital letter or end of string
    private static final Pattern SENTENCE_PATTERN = Pattern.compile(
        "(?<=[.!?])\\s+(?=[A-Z])|(?<=[.!?])\\s*$"
    );
    
    // Pattern for abbreviations that shouldn't end sentences
    private static final Pattern ABBREVIATION_PATTERN = Pattern.compile(
        "\\b(Mr|Mrs|Ms|Dr|Prof|Sr|Jr|Inc|Ltd|Corp|etc|e\\.g|i\\.e|vs|vs\\.|U\\.S|U\\.S\\.A|A\\.M|P\\.M)\\."
    );
    
    public List<String> split(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        List<String> sentences = new ArrayList<>();
        String[] candidates = SENTENCE_PATTERN.split(text);
        
        for (String candidate : candidates) {
            String trimmed = candidate.trim();
            if (!trimmed.isEmpty()) {
                // Check if it's actually an abbreviation
                if (!isAbbreviation(trimmed)) {
                    sentences.add(trimmed);
                } else {
                    // Merge with previous sentence if it's an abbreviation
                    if (!sentences.isEmpty()) {
                        int lastIndex = sentences.size() - 1;
                        sentences.set(lastIndex, sentences.get(lastIndex) + " " + trimmed);
                    } else {
                        sentences.add(trimmed);
                    }
                }
            }
        }
        
        // If no sentences found, return the whole text as one sentence
        if (sentences.isEmpty()) {
            sentences.add(text.trim());
        }
        
        return sentences;
    }
    
    private boolean isAbbreviation(String text) {
        return ABBREVIATION_PATTERN.matcher(text).find();
    }
    
    public List<String> splitPreservingWhitespace(String text) {
        List<String> sentences = split(text);
        // Preserve original whitespace structure if needed
        return sentences;
    }
}

