package be.donovan.spring_ai_rag.demo.config;

import de.flapdoodle.embed.mongo.config.Net;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.mongo.transitions.Mongod;
import de.flapdoodle.embed.mongo.transitions.RunningMongodProcess;
import de.flapdoodle.embed.process.runtime.Network;
import de.flapdoodle.reverse.StateID;
import de.flapdoodle.reverse.TransitionWalker;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@ConditionalOnClass(name = "de.flapdoodle.embed.mongo.transitions.Mongod")
@ConditionalOnProperty(name = "embedded.mongodb.enabled", havingValue = "true", matchIfMissing = true)
public class EmbeddedMongoConfig {
    
    private TransitionWalker.ReachedState<RunningMongodProcess> reachedState;
    
    @Bean
    public RunningMongodProcess embeddedMongoServer() throws IOException {
        String bindIp = "localhost";
        int port = 27017;
        
        Net net = Net.builder()
                .bindIp(bindIp)
                .port(port)
                .isIpv6(Network.localhostIsIPv6())
                .build();
        
        Version.Main version = Version.Main.V8_0;
        
        // Use the Mongod.instance() pattern from the example
        TransitionWalker.ReachedState<RunningMongodProcess> reached = Mongod.instance()
                .transitions(version)
                .replace(de.flapdoodle.reverse.transitions.Start.to(Net.class).initializedWith(net))
                .walker()
                .initState(StateID.of(RunningMongodProcess.class));
        
        reachedState = reached;
        return reached.current();
    }
    
    @PreDestroy
    public void stopEmbeddedMongo() {
        if (reachedState != null) {
            reachedState.close(); // This will stop the MongoDB process
        }
    }
}
