package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;

import java.io.InputStream;
import java.util.List;

public interface DocumentParser {
    /**
     * Parses a document from an input stream
     */
    ParsedDocument parse(InputStream inputStream, String filename) throws DocumentParseException;
    
    /**
     * Extracts text content from the document
     */
    String extractText(InputStream inputStream) throws DocumentParseException;
    
    /**
     * Extracts structural elements from the document
     */
    List<StructuralElement> extractStructure(InputStream inputStream) throws DocumentParseException;
    
    /**
     * Checks if this parser can handle the given file type
     */
    boolean supports(String filename);
    
    /**
     * Result of document parsing
     */
    record ParsedDocument(String text, DocumentStructure structure, List<StructuralElement> elements) {}
    
    class DocumentParseException extends Exception {
        public DocumentParseException(String message) {
            super(message);
        }
        
        public DocumentParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

