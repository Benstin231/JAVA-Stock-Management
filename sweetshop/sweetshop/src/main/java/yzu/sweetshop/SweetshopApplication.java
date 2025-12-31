package yzu.sweetshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SweetshopApplication {

	public static void main(String[] args) {
		SpringApplication.run(SweetshopApplication.class, args);
	}

}
