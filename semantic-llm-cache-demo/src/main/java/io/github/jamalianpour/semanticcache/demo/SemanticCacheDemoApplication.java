package io.github.jamalianpour.semanticcache.demo;

import io.github.jamalianpour.semanticcache.spring.annotation.EnableSemanticCache;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableSemanticCache
public class SemanticCacheDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SemanticCacheDemoApplication.class, args);
    }
}
