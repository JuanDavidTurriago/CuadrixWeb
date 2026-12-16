package co.edu.univalle.cuadrix.metas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients   // FinanzasClient (RF-15.R3)
public class MetasServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(MetasServiceApplication.class, args);
	}

}
