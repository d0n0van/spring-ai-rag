package be.donovan.spring_ai_rag;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "embedded.mongodb.enabled=false")
class SpringAiRagApplicationTests {

	@Test
	void contextLoads() {
	}

}
