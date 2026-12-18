package io.github.fluminia.postbutler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PostbutlerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PostbutlerApplication.class, args);
	}

}
