package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownDocumentParserTest {
    
    private final MarkdownDocumentParser parser = new MarkdownDocumentParser();
    
    @Test
    void testSupportsMarkdownFile() {
        assertThat(parser.supports("test.md")).isTrue();
        assertThat(parser.supports("test.markdown")).isTrue();
        assertThat(parser.supports("test.txt")).isFalse();
        assertThat(parser.supports(null)).isFalse();
    }
    
    @Test
    void testParseSimpleMarkdown() throws Exception {
        String markdown = "# Heading 1\n\nThis is a paragraph.";
        InputStream input = new ByteArrayInputStream(markdown.getBytes(StandardCharsets.UTF_8));
        
        DocumentParser.ParsedDocument parsed = parser.parse(input, "test.md");
        assertThat(parsed.text()).contains("Heading 1");
        assertThat(parsed.text()).contains("This is a paragraph");
        assertThat(parsed.structure()).isNotNull();
    }
    
    @Test
    void testParseWithMultipleHeadings() throws Exception {
        String markdown = "# Heading 1\n\nParagraph 1.\n\n## Heading 2\n\nParagraph 2.";
        InputStream input = new ByteArrayInputStream(markdown.getBytes(StandardCharsets.UTF_8));
        
        DocumentParser.ParsedDocument parsed = parser.parse(input, "test.md");
        DocumentStructure structure = parsed.structure();
        
        assertThat(structure.getHeadings()).hasSize(2);
        assertThat(structure.getParagraphs()).hasSize(2);
        
        StructuralElement h1 = structure.getHeadings().get(0);
        assertThat(h1.getLevel()).isEqualTo(1);
        assertThat(h1.getContent()).contains("Heading 1");
    }
    
    @Test
    void testParseWithCodeBlock() throws Exception {
        String markdown = "```java\npublic class Test {}\n```";
        InputStream input = new ByteArrayInputStream(markdown.getBytes(StandardCharsets.UTF_8));
        
        DocumentParser.ParsedDocument parsed = parser.parse(input, "test.md");
        assertThat(parsed.text()).contains("public class Test");
    }
}

