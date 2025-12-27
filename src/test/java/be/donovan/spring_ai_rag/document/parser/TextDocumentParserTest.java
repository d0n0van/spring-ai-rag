package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class TextDocumentParserTest {
    
    private final TextDocumentParser parser = new TextDocumentParser();
    
    @Test
    void testSupportsTextFile() {
        assertThat(parser.supports("test.txt")).isTrue();
        assertThat(parser.supports("test.text")).isTrue();
        assertThat(parser.supports("test.pdf")).isFalse();
        assertThat(parser.supports(null)).isFalse();
    }
    
    @Test
    void testParseSimpleText() throws Exception {
        String text = "This is a test document.\nIt has multiple lines.";
        InputStream input = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        
        DocumentParser.ParsedDocument parsed = parser.parse(input, "test.txt");
        assertThat(parsed.text()).contains("This is a test document");
        assertThat(parsed.text()).contains("It has multiple lines");
        assertThat(parsed.structure()).isNotNull();
    }
    
    @Test
    void testParseWithHeadings() throws Exception {
        String text = "MAIN HEADING\n\nThis is a paragraph.\n\nAnother paragraph.";
        InputStream input = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        
        DocumentParser.ParsedDocument parsed = parser.parse(input, "test.txt");
        assertThat(parsed.structure().getHeadings()).isNotEmpty();
        assertThat(parsed.structure().getParagraphs()).isNotEmpty();
    }
}

