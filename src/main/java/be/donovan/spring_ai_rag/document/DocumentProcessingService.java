package be.donovan.spring_ai_rag.document;

import be.donovan.spring_ai_rag.document.factory.DocumentParserFactory;
import be.donovan.spring_ai_rag.document.parser.DocumentParser;
import be.donovan.spring_ai_rag.model.DocumentMetadata;
import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.util.StructureParser;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Instant;

@Service
public class DocumentProcessingService {
    
    private final DocumentParserFactory parserFactory;
    private final StructureParser structureParser;
    
    public DocumentProcessingService(
            DocumentParserFactory parserFactory,
            StructureParser structureParser) {
        this.parserFactory = parserFactory;
        this.structureParser = structureParser;
    }
    
    /**
     * Processes a document: parses it and extracts structure
     */
    public ProcessedDocument processDocument(InputStream inputStream, String filename) {
        DocumentParser parser = parserFactory.getParser(filename);
        
        try {
            DocumentParser.ParsedDocument parsed = parser.parse(inputStream, filename);
            
            // Build document structure using StructureParser
            DocumentStructure structure = structureParser.buildStructure(parsed.elements());
            
            // Create metadata
            DocumentMetadata metadata = DocumentMetadata.builder()
                    .source(filename)
                    .documentType(getDocumentType(filename))
                    .timestamp(Instant.now())
                    .build();
            
            return new ProcessedDocument(
                    parsed.text(),
                    structure,
                    metadata,
                    parsed.elements()
            );
        } catch (DocumentParser.DocumentParseException e) {
            throw new DocumentProcessingException("Failed to process document: " + filename, e);
        }
    }
    
    /**
     * Extracts text from a document
     */
    public String extractText(InputStream inputStream, String filename) {
        DocumentParser parser = parserFactory.getParser(filename);
        try {
            return parser.extractText(inputStream);
        } catch (DocumentParser.DocumentParseException e) {
            throw new DocumentProcessingException("Failed to extract text from: " + filename, e);
        }
    }
    
    private String getDocumentType(String filename) {
        if (filename == null) {
            return "unknown";
        }
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) {
            return "PDF";
        } else if (lower.endsWith(".md") || lower.endsWith(".markdown")) {
            return "Markdown";
        } else if (lower.endsWith(".txt") || lower.endsWith(".text")) {
            return "Text";
        }
        return "unknown";
    }
    
    public record ProcessedDocument(
            String text,
            DocumentStructure structure,
            DocumentMetadata metadata,
            java.util.List<be.donovan.spring_ai_rag.model.StructuralElement> elements
    ) {}
    
    public static class DocumentProcessingException extends RuntimeException {
        public DocumentProcessingException(String message) {
            super(message);
        }
        
        public DocumentProcessingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

