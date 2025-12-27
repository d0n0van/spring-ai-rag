package be.donovan.spring_ai_rag;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = SpringAiRagApplication.class)
@TestPropertySource(properties = {
	"embedded.mongodb.enabled=false",
	"spring.ai.ollama.base-url=http://localhost:11434",
	"spring.ai.rag.embedding.model-name=nomic-embed-text"
})
class SpringAiRagApplicationTests {

	@Test
	void contextLoads() {
	}

}
