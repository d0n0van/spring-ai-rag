package be.donovan.spring_ai_rag.util;

import be.donovan.spring_ai_rag.model.DocumentStructure;
import be.donovan.spring_ai_rag.model.StructuralElement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

@Component
public class StructureParser {
    
    /**
     * Builds document structure hierarchy from a list of structural elements
     */
    public DocumentStructure buildStructure(List<StructuralElement> elements) {
        DocumentStructure.DocumentStructureBuilder builder = DocumentStructure.builder();
        
        List<StructuralElement> headings = new ArrayList<>();
        List<StructuralElement> tables = new ArrayList<>();
        List<StructuralElement> paragraphs = new ArrayList<>();
        List<StructuralElement> codeBlocks = new ArrayList<>();
        List<StructuralElement> lists = new ArrayList<>();
        
        for (StructuralElement element : elements) {
            switch (element.getType()) {
                case HEADING -> headings.add(element);
                case TABLE -> tables.add(element);
                case PARAGRAPH -> paragraphs.add(element);
                case CODE_BLOCK -> codeBlocks.add(element);
                case LIST -> lists.add(element);
            }
        }
        
        builder.headings(headings)
               .tables(tables)
               .paragraphs(paragraphs)
               .codeBlocks(codeBlocks)
               .lists(lists);
        
        // Build heading hierarchy
        DocumentStructure.HeadingNode hierarchy = buildHeadingHierarchy(headings);
        builder.hierarchy(hierarchy);
        
        return builder.build();
    }
    
    /**
     * Builds a hierarchical tree structure from headings
     */
    private DocumentStructure.HeadingNode buildHeadingHierarchy(List<StructuralElement> headings) {
        if (headings.isEmpty()) {
            return null;
        }
        
        Stack<DocumentStructure.HeadingNode> stack = new Stack<>();
        DocumentStructure.HeadingNode root = null;
        
        for (StructuralElement heading : headings) {
            DocumentStructure.HeadingNode node = DocumentStructure.HeadingNode.builder()
                    .heading(heading)
                    .children(new ArrayList<>())
                    .build();
            
            if (root == null) {
                root = node;
                stack.push(node);
            } else {
                // Find the appropriate parent based on heading level
                while (!stack.isEmpty()) {
                    DocumentStructure.HeadingNode parent = stack.peek();
                    int parentLevel = parent.getHeading().getLevel() != null ? 
                                     parent.getHeading().getLevel() : 0;
                    int currentLevel = heading.getLevel() != null ? 
                                      heading.getLevel() : 0;
                    
                    if (currentLevel > parentLevel) {
                        // Current heading is a child of the parent
                        node.setParent(parent);
                        parent.getChildren().add(node);
                        stack.push(node);
                        break;
                    } else {
                        // Pop until we find the right parent level
                        stack.pop();
                    }
                }
                
                if (stack.isEmpty()) {
                    // This is a new root-level heading
                    root = node;
                    stack.push(node);
                }
            }
        }
        
        return root;
    }
    
    /**
     * Finds the parent heading for a given position in the document
     */
    public String findParentHeading(int position, DocumentStructure structure) {
        if (structure == null || structure.getHeadings() == null) {
            return null;
        }
        
        StructuralElement closestHeading = null;
        int closestDistance = Integer.MAX_VALUE;
        
        for (StructuralElement heading : structure.getHeadings()) {
            if (heading.getStartPosition() <= position && 
                heading.getEndPosition() >= position) {
                int distance = position - heading.getStartPosition();
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestHeading = heading;
                }
            }
        }
        
        return closestHeading != null ? closestHeading.getContent() : null;
    }
    
    /**
     * Gets the full heading path (breadcrumb) for a given position
     */
    public List<String> getHeadingPath(int position, DocumentStructure structure) {
        List<String> path = new ArrayList<>();
        
        if (structure == null || structure.getHeadings() == null) {
            return path;
        }
        
        // Find all headings that contain this position, ordered by level
        List<StructuralElement> containingHeadings = new ArrayList<>();
        for (StructuralElement heading : structure.getHeadings()) {
            if (heading.getStartPosition() <= position && 
                heading.getEndPosition() >= position) {
                containingHeadings.add(heading);
            }
        }
        
        // Sort by level (ascending) to get the hierarchy
        containingHeadings.sort((h1, h2) -> {
            int level1 = h1.getLevel() != null ? h1.getLevel() : 0;
            int level2 = h2.getLevel() != null ? h2.getLevel() : 0;
            return Integer.compare(level1, level2);
        });
        
        for (StructuralElement heading : containingHeadings) {
            path.add(heading.getContent());
        }
        
        return path;
    }
}

