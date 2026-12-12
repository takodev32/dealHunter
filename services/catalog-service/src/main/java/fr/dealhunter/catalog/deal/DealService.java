package fr.dealhunter.catalog.deal;

import fr.dealhunter.catalog.event.DealDetectedEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DealService {

    public static final String TOP_DEALS_CACHE = "topDeals";

    private final DealRepository repository;

    public DealService(DealRepository repository) {
        this.repository = repository;
    }

    /**
     * Upsert idempotent : rejouer le même événement Kafka ne crée pas de doublon
     * (clé métier source + externalId, contrainte unique en base).
     */
    @Transactional
    @CacheEvict(cacheNames = TOP_DEALS_CACHE, allEntries = true)
    public Deal upsert(DealDetectedEvent evt) {
        Deal deal = repository.findBySourceAndExternalId(evt.source(), evt.externalId())
                .orElseGet(() -> Deal.create(evt.source(), evt.externalId()));
        deal.refresh(evt.title(), evt.imageUrl(), evt.affiliateUrl(), evt.category(),
                evt.originalPrice(), evt.dealPrice(), evt.currency(), evt.detectedAt());
        return repository.save(deal);
    }

    @Transactional(readOnly = true)
    @Cacheable(TOP_DEALS_CACHE)
    public List<DealResponse> topDeals() {
        return repository.findTop20ByOrderByDiscountPercentDesc().stream().map(DealResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<DealResponse> search(String category, Pageable pageable) {
        Page<Deal> page = (category == null || category.isBlank())
                ? repository.findAll(pageable)
                : repository.findByCategoryIgnoreCase(category, pageable);
        return page.map(DealResponse::from);
    }

    @Transactional(readOnly = true)
    public DealResponse get(UUID id) {
        return repository.findById(id).map(DealResponse::from)
                .orElseThrow(() -> new DealNotFoundException(id));
    }
}
