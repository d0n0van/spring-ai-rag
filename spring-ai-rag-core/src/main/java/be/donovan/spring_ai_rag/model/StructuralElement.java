package be.donovan.spring_ai_rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StructuralElement {
    public enum Type {
        HEADING, TABLE, PARAGRAPH, CODE_BLOCK, LIST
    }

    private Type type;
    private int startPosition;
    private int endPosition;
    private String content;
    private Integer level; // For headings (H1-H6)
    private String parentHeading; // Parent heading context
}

