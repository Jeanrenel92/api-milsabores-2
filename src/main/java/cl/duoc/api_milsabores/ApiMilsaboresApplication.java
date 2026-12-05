package cl.duoc.api_milsabores;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ApiMilsaboresApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiMilsaboresApplication.class, args);
	}

}
