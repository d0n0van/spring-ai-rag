package be.donovan.spring_ai_rag.demo.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class QueryRequest {
    @NotBlank(message = "Query cannot be empty")
    @Size(min = 3, max = 1000, message = "Query must be between 3 and 1000 characters")
    private String query;
}

