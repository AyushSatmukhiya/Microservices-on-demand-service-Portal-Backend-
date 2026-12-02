package com.cataloguser.Controller;

import com.cataloguser.Dto.CategoryRequest;
import com.cataloguser.Dto.ListingRequest;
import com.cataloguser.Repository.CategoryRepository;
import com.cataloguser.Repository.ProviderListingRepository;
import com.cataloguser.client.UserClient;
import com.cataloguser.entity.ProviderListing;
import com.cataloguser.entity.ServiceCategory;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {

    private final CategoryRepository categoryRepository;
    private final ProviderListingRepository listingRepository;
    private final UserClient userClient;

    @PostMapping("/categories")
    public ResponseEntity<?> createCategory(@Valid @RequestBody CategoryRequest req) {
        ServiceCategory category = new ServiceCategory();
        category.setName(req.getName());
        category.setDescription(req.getDescription());
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @GetMapping("/categories")
    public List<ServiceCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    @PostMapping("/services")
    public ResponseEntity<?> createListing(@Valid @RequestBody ListingRequest req) {
        Long providerId = req.getProviderId();
        Long categoryId = req.getCategoryId();

        Map<String, Object> user = userClient.getUserById(providerId);
        if (!"PROVIDER".equals(user.get("role").toString())) {
            throw new RuntimeException("Only PROVIDER users can list services");
        }

        ServiceCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + categoryId));

        ProviderListing listing = ProviderListing.builder()
                .providerId(providerId)
                .providerName(user.get("fullName").toString())
                .category(category)
                .title(req.getTitle())
                .description(req.getDescription())
                .hourlyRate(req.getHourlyRate())
                .city(req.getCity())
                .available(true)
                .build();

        return ResponseEntity.ok(listingRepository.save(listing));
    }

    @GetMapping("/services/search")
    public List<ProviderListing> searchByCity(@RequestParam String city) {
        return listingRepository.findByCityIgnoreCaseAndAvailableTrue(city);
    }

    @GetMapping("/services/{id}")
    public ProviderListing getListingById(@PathVariable Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service listing not found with ID: " + id));
    }
}