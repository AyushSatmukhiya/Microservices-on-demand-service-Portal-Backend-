package com.cataloguser;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ServiceCatalogServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiceCatalogServiceApplication.class, args);
	}

}
