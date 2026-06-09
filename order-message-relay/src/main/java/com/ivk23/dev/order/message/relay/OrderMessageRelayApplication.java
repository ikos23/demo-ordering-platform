package com.ivk23.dev.order.message.relay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class OrderMessageRelayApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderMessageRelayApplication.class, args);
    }

}
