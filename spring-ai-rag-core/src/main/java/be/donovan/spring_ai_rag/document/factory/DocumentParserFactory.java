package be.donovan.spring_ai_rag.document.factory;

import be.donovan.spring_ai_rag.document.parser.DocumentParser;
import be.donovan.spring_ai_rag.document.parser.MarkdownDocumentParser;
import be.donovan.spring_ai_rag.document.parser.PdfDocumentParser;
import be.donovan.spring_ai_rag.document.parser.TextDocumentParser;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentParserFactory {
    
    private final List<DocumentParser> parsers;
    
    public DocumentParserFactory(
            TextDocumentParser textParser,
            PdfDocumentParser pdfParser,
            MarkdownDocumentParser markdownParser) {
        this.parsers = List.of(textParser, pdfParser, markdownParser);
    }
    
    /**
     * Creates or returns the appropriate parser for the given filename
     */
    public DocumentParser getParser(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }
        
        return parsers.stream()
                .filter(parser -> parser.supports(filename))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                    "No parser found for file: " + filename));
    }
    
    /**
     * Gets all available parsers
     */
    public List<DocumentParser> getAllParsers() {
        return parsers;
    }
}

