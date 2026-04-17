package luizrd.mensageria;

import luizrd.mensageria.config.EnvLoader;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class MensageriaApplication {

	public static void main(String[] args) {

		new EnvLoader();

		SpringApplication.run(MensageriaApplication.class, args);
	}

}
