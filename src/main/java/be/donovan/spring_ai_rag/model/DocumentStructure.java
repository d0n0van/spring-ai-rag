package be.donovan.spring_ai_rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentStructure {
    @Builder.Default
    private List<StructuralElement> headings = new ArrayList<>();
    
    @Builder.Default
    private List<StructuralElement> tables = new ArrayList<>();
    
    @Builder.Default
    private List<StructuralElement> paragraphs = new ArrayList<>();
    
    @Builder.Default
    private List<StructuralElement> codeBlocks = new ArrayList<>();
    
    @Builder.Default
    private List<StructuralElement> lists = new ArrayList<>();
    
    // Heading hierarchy tree representation
    private HeadingNode hierarchy;
    
    public static class DocumentStructureBuilder {
        private List<StructuralElement> headings;
        private List<StructuralElement> tables;
        private List<StructuralElement> paragraphs;
        
        public DocumentStructureBuilder addHeading(StructuralElement heading) {
            if (this.headings == null) {
                this.headings = new ArrayList<>();
            }
            this.headings.add(heading);
            return this;
        }
        
        public DocumentStructureBuilder addTable(StructuralElement table) {
            if (this.tables == null) {
                this.tables = new ArrayList<>();
            }
            this.tables.add(table);
            return this;
        }
        
        public DocumentStructureBuilder addParagraph(StructuralElement paragraph) {
            if (this.paragraphs == null) {
                this.paragraphs = new ArrayList<>();
            }
            this.paragraphs.add(paragraph);
            return this;
        }
        
        public DocumentStructure build() {
            DocumentStructure structure = new DocumentStructure();
            structure.setHeadings(this.headings != null ? this.headings : new ArrayList<>());
            structure.setTables(this.tables != null ? this.tables : new ArrayList<>());
            structure.setParagraphs(this.paragraphs != null ? this.paragraphs : new ArrayList<>());
            structure.setCodeBlocks(new ArrayList<>());
            structure.setLists(new ArrayList<>());
            return structure;
        }
    }
    
    @Data
    @Builder
    public static class HeadingNode {
        private StructuralElement heading;
        @Builder.Default
        private List<HeadingNode> children = new ArrayList<>();
        private HeadingNode parent;
    }
}

