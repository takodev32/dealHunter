package fr.dealhunter.catalog.deal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DealRepository extends JpaRepository<Deal, UUID> {

    Optional<Deal> findBySourceAndExternalId(String source, String externalId);

    Page<Deal> findByCategoryIgnoreCase(String category, Pageable pageable);

    List<Deal> findTop20ByOrderByDiscountPercentDesc();
}
