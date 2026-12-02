package com.paymentUser;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PaymentReviewServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentReviewServiceApplication.class, args);
	}

}
