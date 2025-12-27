package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class TextDocumentParser implements DocumentParser {
    
    // Pattern to detect potential headings (lines that are all caps, short, or end with colon)
    private static final Pattern HEADING_PATTERN = Pattern.compile(
        "^[A-Z][A-Z\\s]{0,50}(:)?$|^[A-Z][^.!?]{0,50}:$"
    );
    
    @Override
    public ParsedDocument parse(InputStream inputStream, String filename) throws DocumentParseException {
        String text = extractText(inputStream);
        List<StructuralElement> elements = extractStructureFromText(text);
        DocumentStructure structure = buildStructure(elements);
        return new ParsedDocument(text, structure, elements);
    }
    
    @Override
    public String extractText(InputStream inputStream) throws DocumentParseException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append("\n");
            }
            return text.toString();
        } catch (IOException e) {
            throw new DocumentParseException("Failed to read text document", e);
        }
    }
    
    @Override
    public List<StructuralElement> extractStructure(InputStream inputStream) throws DocumentParseException {
        String text = extractText(inputStream);
        return extractStructureFromText(text);
    }
    
    @Override
    public boolean supports(String filename) {
        if (filename == null) {
            return false;
        }
        String lower = filename.toLowerCase();
        return lower.endsWith(".txt") || lower.endsWith(".text");
    }
    
    private List<StructuralElement> extractStructureFromText(String text) {
        List<StructuralElement> elements = new ArrayList<>();
        String[] lines = text.split("\n");
        
        int currentPosition = 0;
        StringBuilder currentParagraph = new StringBuilder();
        int paragraphStart = 0;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int lineStart = currentPosition;
            int lineEnd = currentPosition + line.length();
            
            // Check if line is empty (paragraph break)
            if (line.trim().isEmpty()) {
                // Save current paragraph if it has content
                if (currentParagraph.length() > 0) {
                    elements.add(StructuralElement.builder()
                            .type(StructuralElement.Type.PARAGRAPH)
                            .startPosition(paragraphStart)
                            .endPosition(currentPosition)
                            .content(currentParagraph.toString().trim())
                            .build());
                    currentParagraph = new StringBuilder();
                }
                currentPosition = lineEnd + 1; // +1 for newline
                continue;
            }
            
            // Check if line might be a heading
            if (HEADING_PATTERN.matcher(line.trim()).matches() && 
                (i == 0 || lines[i-1].trim().isEmpty())) {
                // Save previous paragraph if exists
                if (currentParagraph.length() > 0) {
                    elements.add(StructuralElement.builder()
                            .type(StructuralElement.Type.PARAGRAPH)
                            .startPosition(paragraphStart)
                            .endPosition(lineStart)
                            .content(currentParagraph.toString().trim())
                            .build());
                    currentParagraph = new StringBuilder();
                }
                
                // Determine heading level (simple heuristic: all caps = H1, otherwise H2)
                int level = line.equals(line.toUpperCase()) ? 1 : 2;
                
                elements.add(StructuralElement.builder()
                        .type(StructuralElement.Type.HEADING)
                        .startPosition(lineStart)
                        .endPosition(lineEnd)
                        .content(line.trim())
                        .level(level)
                        .build());
                
                paragraphStart = lineEnd + 1;
            } else {
                // Add to current paragraph
                if (currentParagraph.length() > 0) {
                    currentParagraph.append(" ");
                }
                currentParagraph.append(line);
            }
            
            currentPosition = lineEnd + 1; // +1 for newline
        }
        
        // Add final paragraph if exists
        if (currentParagraph.length() > 0) {
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.PARAGRAPH)
                    .startPosition(paragraphStart)
                    .endPosition(currentPosition)
                    .content(currentParagraph.toString().trim())
                    .build());
        }
        
        return elements;
    }
    
    private DocumentStructure buildStructure(List<StructuralElement> elements) {
        return DocumentStructure.builder()
                .headings(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.HEADING)
                        .toList())
                .paragraphs(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.PARAGRAPH)
                        .toList())
                .build();
    }
}

