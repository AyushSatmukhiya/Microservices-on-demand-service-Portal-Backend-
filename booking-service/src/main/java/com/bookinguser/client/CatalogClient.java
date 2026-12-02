package com.bookinguser.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "SERVICE-CATALOG-SERVICE", path = "/api/services")
public interface CatalogClient {
    @GetMapping("/{id}")
    Map<String, Object> getListingById(@PathVariable("id") Long id);
}