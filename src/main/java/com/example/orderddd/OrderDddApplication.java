package com.example.orderddd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class OrderDddApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderDddApplication.class, args);
    }
}
