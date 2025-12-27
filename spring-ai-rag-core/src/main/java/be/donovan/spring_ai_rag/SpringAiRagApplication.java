package be.donovan.spring_ai_rag;

import be.donovan.spring_ai_rag.config.SemanticRagAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class SpringAiRagApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringAiRagApplication.class, args);
	}

}
