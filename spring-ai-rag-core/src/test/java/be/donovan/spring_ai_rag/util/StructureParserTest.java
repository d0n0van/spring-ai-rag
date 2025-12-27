package be.donovan.spring_ai_rag.util;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StructureParserTest {
    
    private final StructureParser parser = new StructureParser();
    
    @Test
    void testBuildStructureWithHeadings() {
        StructuralElement heading = StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content("Heading 1")
                .level(1)
                .startPosition(0)
                .endPosition(10)
                .build();
        
        StructuralElement paragraph = StructuralElement.builder()
                .type(StructuralElement.Type.PARAGRAPH)
                .content("This is a paragraph.")
                .startPosition(11)
                .endPosition(30)
                .build();
        
        DocumentStructure structure = parser.buildStructure(List.of(heading, paragraph));
        
        assertThat(structure).isNotNull();
        assertThat(structure.getHeadings()).hasSize(1);
        assertThat(structure.getParagraphs()).hasSize(1);
    }
    
    @Test
    void testBuildStructureEmpty() {
        DocumentStructure structure = parser.buildStructure(List.of());
        
        assertThat(structure).isNotNull();
        assertThat(structure.getHeadings()).isEmpty();
        assertThat(structure.getParagraphs()).isEmpty();
    }
    
    @Test
    void testFindParentHeading() {
        StructuralElement h1 = StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content("Main Heading")
                .level(1)
                .startPosition(0)
                .endPosition(13)
                .build();
        
        StructuralElement h2 = StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content("Sub Heading")
                .level(2)
                .startPosition(50)
                .endPosition(62)
                .build();
        
        DocumentStructure structure = DocumentStructure.builder()
                .headings(List.of(h1, h2))
                .build();
        
        // Position 25 is after h1 ends (13) but before h2 starts (50)
        // Should find h1 as the most recent heading before position 25
        String parentHeading = parser.findParentHeading(25, structure);
        assertThat(parentHeading).isEqualTo("Main Heading");
    }
    
    @Test
    void testGetHeadingPath() {
        StructuralElement h1 = StructuralElement.builder()
                .type(StructuralElement.Type.HEADING)
                .content("Main Heading")
                .level(1)
                .startPosition(0)
                .endPosition(13)
                .build();
        
        DocumentStructure structure = DocumentStructure.builder()
                .headings(List.of(h1))
                .build();
        
        // Position 10 is within h1 (0-13), so it should be in the path
        List<String> path = parser.getHeadingPath(10, structure);
        assertThat(path).isNotEmpty();
        assertThat(path).contains("Main Heading");
        
        // Position 25 is after h1 ends, should still find h1
        path = parser.getHeadingPath(25, structure);
        assertThat(path).isNotEmpty();
        assertThat(path).contains("Main Heading");
    }
}

