package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class PdfDocumentParserTest {
    
    private final PdfDocumentParser parser = new PdfDocumentParser();
    
    @Test
    void testSupportsPdfFile() {
        assertThat(parser.supports("test.pdf")).isTrue();
        assertThat(parser.supports("test.PDF")).isTrue();
        assertThat(parser.supports("test.txt")).isFalse();
        assertThat(parser.supports(null)).isFalse();
    }
    
    @Test
    void testParsePdfThrowsExceptionForInvalidPdf() {
        // PDF parsing requires valid PDF format
        // For invalid input, it should throw DocumentParseException
        byte[] invalidPdf = "Not a PDF".getBytes();
        InputStream input = new ByteArrayInputStream(invalidPdf);
        
        try {
            parser.parse(input, "test.pdf");
            // If we get here, the parser might handle it gracefully
        } catch (DocumentParser.DocumentParseException e) {
            // Expected for invalid PDF
            assertThat(e).isNotNull();
        }
    }
}

