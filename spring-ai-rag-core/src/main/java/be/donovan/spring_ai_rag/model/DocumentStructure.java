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
    
    @Data
    @Builder
    public static class HeadingNode {
        private StructuralElement heading;
        @Builder.Default
        private List<HeadingNode> children = new ArrayList<>();
        private HeadingNode parent;
    }
}

