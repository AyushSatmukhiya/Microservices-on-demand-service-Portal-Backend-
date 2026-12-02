package com.cataloguser.Repository;

import com.cataloguser.entity.ProviderListing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProviderListingRepository extends JpaRepository<ProviderListing, Long> {
    List<ProviderListing> findByCityIgnoreCaseAndAvailableTrue(String city);
}