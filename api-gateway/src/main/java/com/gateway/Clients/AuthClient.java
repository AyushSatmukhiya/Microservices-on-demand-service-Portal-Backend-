package com.gateway.Clients; 

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "AUTH-USER-SERVICE")
public interface AuthClient {

    @GetMapping("/api/auth/validate")
    Map<String, Object> validateToken(@RequestParam("token") String token);
}