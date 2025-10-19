package com.springtechie.apigateway;

import com.springtechie.inventory_service.EnableEurekaClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableEurekaClient
public class ApiGatewayApplication {
    public static void main(String args[])
    {
        SpringApplication.run(ApiGatewayApplication.class,args);
    }

}
