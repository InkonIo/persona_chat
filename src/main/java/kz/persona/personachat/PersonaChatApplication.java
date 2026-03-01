package kz.persona.personachat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import reactor.core.publisher.Hooks;

@EnableFeignClients
@SpringBootApplication
public class PersonaChatApplication {
    public static void main(String[] args) {
        Hooks.onErrorDropped(throwable -> {
        });
        SpringApplication.run(PersonaChatApplication.class, args);
    }

}
