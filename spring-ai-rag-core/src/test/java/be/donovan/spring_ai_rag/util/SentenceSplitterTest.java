package be.donovan.spring_ai_rag.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SentenceSplitterTest {
    
    private final SentenceSplitter splitter = new SentenceSplitter();
    
    @Test
    void testSimpleSentence() {
        String text = "This is a sentence.";
        List<String> sentences = splitter.split(text);
        
        assertThat(sentences).hasSize(1);
        assertThat(sentences.get(0)).isEqualTo("This is a sentence.");
    }
    
    @Test
    void testMultipleSentences() {
        String text = "First sentence. Second sentence. Third sentence.";
        List<String> sentences = splitter.split(text);
        
        assertThat(sentences).hasSize(3);
        assertThat(sentences.get(0)).isEqualTo("First sentence.");
        assertThat(sentences.get(1)).isEqualTo("Second sentence.");
        assertThat(sentences.get(2)).isEqualTo("Third sentence.");
    }
    
    @Test
    void testEmptyText() {
        List<String> sentences = splitter.split("");
        assertThat(sentences).isEmpty();
    }
    
    @Test
    void testNullText() {
        List<String> sentences = splitter.split(null);
        assertThat(sentences).isEmpty();
    }
}

