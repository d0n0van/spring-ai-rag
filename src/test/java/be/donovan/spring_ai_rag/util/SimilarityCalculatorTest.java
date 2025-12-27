package be.donovan.spring_ai_rag.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimilarityCalculatorTest {
    
    private final SimilarityCalculator calculator = new SimilarityCalculator();
    
    @Test
    void testCosineSimilarityIdentical() {
        List<Double> vec1 = List.of(1.0, 0.0, 0.0);
        List<Double> vec2 = List.of(1.0, 0.0, 0.0);
        
        double similarity = calculator.cosineSimilarity(vec1, vec2);
        assertThat(similarity).isEqualTo(1.0);
    }
    
    @Test
    void testCosineSimilarityOrthogonal() {
        List<Double> vec1 = List.of(1.0, 0.0);
        List<Double> vec2 = List.of(0.0, 1.0);
        
        double similarity = calculator.cosineSimilarity(vec1, vec2);
        assertThat(similarity).isEqualTo(0.0);
    }
    
    @Test
    void testCosineSimilarityDifferentDimensions() {
        List<Double> vec1 = List.of(1.0, 0.0);
        List<Double> vec2 = List.of(1.0, 0.0, 0.0);
        
        assertThatThrownBy(() -> calculator.cosineSimilarity(vec1, vec2))
                .isInstanceOf(IllegalArgumentException.class);
    }
    
    @Test
    void testCosineSimilarityEmpty() {
        List<Double> vec1 = List.of();
        List<Double> vec2 = List.of();
        
        double similarity = calculator.cosineSimilarity(vec1, vec2);
        assertThat(similarity).isEqualTo(0.0);
    }
}

