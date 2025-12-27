package be.donovan.spring_ai_rag.document.factory;

import be.donovan.spring_ai_rag.document.parser.DocumentParser;
import be.donovan.spring_ai_rag.document.parser.MarkdownDocumentParser;
import be.donovan.spring_ai_rag.document.parser.PdfDocumentParser;
import be.donovan.spring_ai_rag.document.parser.TextDocumentParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentParserFactoryTest {
    
    @Test
    void testGetParserForTextFile() {
        TextDocumentParser textParser = new TextDocumentParser();
        PdfDocumentParser pdfParser = new PdfDocumentParser();
        MarkdownDocumentParser mdParser = new MarkdownDocumentParser();
        
        DocumentParserFactory factory = new DocumentParserFactory(
                textParser, pdfParser, mdParser);
        
        DocumentParser parser = factory.getParser("test.txt");
        assertThat(parser).isInstanceOf(TextDocumentParser.class);
    }
    
    @Test
    void testGetParserForPdfFile() {
        TextDocumentParser textParser = new TextDocumentParser();
        PdfDocumentParser pdfParser = new PdfDocumentParser();
        MarkdownDocumentParser mdParser = new MarkdownDocumentParser();
        
        DocumentParserFactory factory = new DocumentParserFactory(
                textParser, pdfParser, mdParser);
        
        DocumentParser parser = factory.getParser("test.pdf");
        assertThat(parser).isInstanceOf(PdfDocumentParser.class);
    }
    
    @Test
    void testGetParserForMarkdownFile() {
        TextDocumentParser textParser = new TextDocumentParser();
        PdfDocumentParser pdfParser = new PdfDocumentParser();
        MarkdownDocumentParser mdParser = new MarkdownDocumentParser();
        
        DocumentParserFactory factory = new DocumentParserFactory(
                textParser, pdfParser, mdParser);
        
        DocumentParser parser = factory.getParser("test.md");
        assertThat(parser).isInstanceOf(MarkdownDocumentParser.class);
    }
    
    @Test
    void testGetParserThrowsExceptionForUnsupportedExtension() {
        TextDocumentParser textParser = new TextDocumentParser();
        PdfDocumentParser pdfParser = new PdfDocumentParser();
        MarkdownDocumentParser mdParser = new MarkdownDocumentParser();
        DocumentParserFactory factory = new DocumentParserFactory(textParser, pdfParser, mdParser);
        
        assertThatThrownBy(() -> factory.getParser("test.xyz"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No parser found");
    }
}

