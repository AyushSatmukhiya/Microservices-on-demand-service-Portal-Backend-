package com.cataloguser.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "provider_listings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderListing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long providerId;
    private String providerName;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private ServiceCategory category;

    private String title;
    private String description;
    private BigDecimal hourlyRate;
    private String city;
    private boolean available;
}