package be.donovan.spring_ai_rag.document.parser;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class MarkdownDocumentParser implements DocumentParser {
    
    private final Parser markdownParser = Parser.builder().build();
    
    @Override
    public ParsedDocument parse(InputStream inputStream, String filename) throws DocumentParseException {
        String text = extractText(inputStream);
        List<StructuralElement> elements = extractStructureFromText(text);
        DocumentStructure structure = buildStructure(elements);
        return new ParsedDocument(text, structure, elements);
    }
    
    @Override
    public String extractText(InputStream inputStream) throws DocumentParseException {
        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DocumentParseException("Failed to read markdown document", e);
        }
    }
    
    @Override
    public List<StructuralElement> extractStructure(InputStream inputStream) throws DocumentParseException {
        String text = extractText(inputStream);
        return extractStructureFromText(text);
    }
    
    private List<StructuralElement> extractStructureFromText(String text) {
        org.commonmark.node.Node node = markdownParser.parse(text);
        
        StructureExtractor extractor = new StructureExtractor(text);
        if (node instanceof org.commonmark.node.Document) {
            ((org.commonmark.node.Document) node).accept(extractor);
        }
        return extractor.getElements();
    }
    
    @Override
    public boolean supports(String filename) {
        if (filename == null) {
            return false;
        }
        String lower = filename.toLowerCase();
        return lower.endsWith(".md") || lower.endsWith(".markdown");
    }
    
    private DocumentStructure buildStructure(List<StructuralElement> elements) {
        return DocumentStructure.builder()
                .headings(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.HEADING)
                        .toList())
                .tables(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.TABLE)
                        .toList())
                .paragraphs(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.PARAGRAPH)
                        .toList())
                .codeBlocks(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.CODE_BLOCK)
                        .toList())
                .lists(elements.stream()
                        .filter(e -> e.getType() == StructuralElement.Type.LIST)
                        .toList())
                .build();
    }
    
    private static class StructureExtractor extends AbstractVisitor {
        private final String text;
        private final List<StructuralElement> elements = new ArrayList<>();
        private int currentPosition = 0;
        
        public StructureExtractor(String text) {
            this.text = text;
        }
        
        @Override
        public void visit(Heading heading) {
            String content = extractText(heading);
            int start = text.indexOf(content, currentPosition);
            if (start == -1) {
                start = currentPosition;
            }
            int end = start + content.length();
            currentPosition = end;
            
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.HEADING)
                    .startPosition(start)
                    .endPosition(end)
                    .content(content)
                    .level(heading.getLevel())
                    .build());
            
            super.visit(heading);
        }
        
        @Override
        public void visit(org.commonmark.node.Paragraph paragraph) {
            String content = extractText(paragraph);
            int start = text.indexOf(content, currentPosition);
            if (start == -1) {
                start = currentPosition;
            }
            int end = start + content.length();
            currentPosition = end;
            
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.PARAGRAPH)
                    .startPosition(start)
                    .endPosition(end)
                    .content(content)
                    .build());
            
            super.visit(paragraph);
        }
        
        @Override
        public void visit(FencedCodeBlock codeBlock) {
            int start = currentPosition;
            String content = codeBlock.getLiteral();
            int end = start + content.length();
            
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.CODE_BLOCK)
                    .startPosition(start)
                    .endPosition(end)
                    .content(content)
                    .build());
            
            super.visit(codeBlock);
        }
        
        @Override
        public void visit(org.commonmark.node.BulletList list) {
            int start = currentPosition;
            String content = extractText(list);
            int end = start + content.length();
            
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.LIST)
                    .startPosition(start)
                    .endPosition(end)
                    .content(content)
                    .build());
            
            super.visit(list);
        }
        
        @Override
        public void visit(org.commonmark.node.OrderedList list) {
            int start = currentPosition;
            String content = extractText(list);
            int end = start + content.length();
            
            elements.add(StructuralElement.builder()
                    .type(StructuralElement.Type.LIST)
                    .startPosition(start)
                    .endPosition(end)
                    .content(content)
                    .build());
            
            super.visit(list);
        }
        
        // Table support removed - CommonMark 0.22 doesn't have Table node
        // Tables would need to be parsed from raw markdown
        
        private String extractText(Node node) {
            StringBuilder text = new StringBuilder();
            Node child = node.getFirstChild();
            while (child != null) {
                if (child instanceof Text) {
                    text.append(((Text) child).getLiteral());
                } else {
                    text.append(extractText(child));
                }
                child = child.getNext();
            }
            return text.toString();
        }
        
        public List<StructuralElement> getElements() {
            return elements;
        }
    }
}

