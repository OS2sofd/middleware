package dk.digitalidentity.cics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CicsAccountOrdererApplication {

	public static void main(String[] args) {
		SpringApplication.run(CicsAccountOrdererApplication.class, args);
	}

}
