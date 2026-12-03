package com.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;


@SpringBootApplication
@EnableFeignClients
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}
	@Bean
    public RouterFunction<ServerResponse> authServiceRoute() {
        return GatewayRouterFunctions.route("auth-user-service")
                .route(GatewayRequestPredicates.path("/api/auth/**", "/api/users/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("AUTH-USER-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> catalogServiceRoute() {
        return GatewayRouterFunctions.route("service-catalog-service")
                .route(GatewayRequestPredicates.path("/api/categories/**", "/api/services/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("SERVICE-CATALOG-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> bookingServiceRoute() {
        return GatewayRouterFunctions.route("booking-service")
                .route(GatewayRequestPredicates.path("/api/bookings/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("BOOKING-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> paymentReviewServiceRoute() {
        return GatewayRouterFunctions.route("payment-review-service")
                .route(GatewayRequestPredicates.path("/api/payments/**", "/api/reviews/**", "/api/booking-summary/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("PAYMENT-REVIEW-SERVICE"))
                .build();
    }
}
