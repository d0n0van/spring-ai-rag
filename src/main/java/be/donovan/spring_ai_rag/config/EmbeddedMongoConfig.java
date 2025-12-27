package be.donovan.spring_ai_rag.config;

import de.flapdoodle.embed.mongo.MongodExecutable;
import de.flapdoodle.embed.mongo.MongodStarter;
import de.flapdoodle.embed.mongo.config.ImmutableMongodConfig;
import de.flapdoodle.embed.mongo.config.MongodConfig;
import de.flapdoodle.embed.mongo.config.Net;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.process.runtime.Network;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@ConditionalOnClass(name = "de.flapdoodle.embed.mongo.MongodStarter")
@ConditionalOnProperty(name = "embedded.mongodb.enabled", havingValue = "true", matchIfMissing = true)
public class EmbeddedMongoConfig {
    
    private MongodExecutable mongodExecutable;
    
    @Bean
    public MongodExecutable embeddedMongoServer() throws IOException {
        MongodStarter starter = MongodStarter.getDefaultInstance();
        
        String bindIp = "localhost";
        int port = 27017;
        
        ImmutableMongodConfig mongodConfig = MongodConfig.builder()
                .version(Version.Main.PRODUCTION)
                .net(new Net(bindIp, port, Network.localhostIsIPv6()))
                .build();
        
        mongodExecutable = starter.prepare(mongodConfig);
        mongodExecutable.start();
        
        return mongodExecutable;
    }
    
    @PreDestroy
    public void stopEmbeddedMongo() {
        if (mongodExecutable != null) {
            mongodExecutable.stop();
        }
    }
}

