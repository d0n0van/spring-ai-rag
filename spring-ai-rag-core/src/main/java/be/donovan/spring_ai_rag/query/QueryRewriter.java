package be.donovan.spring_ai_rag.query;

import be.donovan.spring_ai_rag.config.SemanticRagProperties;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class QueryRewriter {
    
    private final ChatModel chatModel;
    private final SemanticRagProperties properties;
    
    public QueryRewriter(ChatModel chatModel, SemanticRagProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
    }
    
    public String rewriteQuery(String query) {
        if (!properties.getQuery().getRewriting().isEnabled()) {
            return query;
        }
        
        String promptTemplate = """
            Rewrite the following query to improve retrieval quality.
            Expand abbreviations, clarify ambiguous terms, and add context.
            
            Original Query: {query}
            
            Provide a rewritten query that is clearer and more specific.
            """;
        
        PromptTemplate template = new PromptTemplate(promptTemplate);
        Prompt prompt = template.create(Map.of("query", query));
        
        var chatResponse = chatModel.call(prompt);
        return chatResponse.getResult().getOutput().toString().trim();
    }
}

