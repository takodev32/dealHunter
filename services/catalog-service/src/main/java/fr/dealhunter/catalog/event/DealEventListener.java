package fr.dealhunter.catalog.event;

import fr.dealhunter.catalog.deal.DealService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DealEventListener {

    private static final Logger log = LoggerFactory.getLogger(DealEventListener.class);

    private final DealService dealService;

    public DealEventListener(DealService dealService) {
        this.dealService = dealService;
    }

    @KafkaListener(topics = "${dealhunter.topics.deals-detected}", groupId = "catalog-service")
    public void onDealDetected(DealDetectedEvent evt) {
        var deal = dealService.upsert(evt);
        log.debug("Deal {} / {} enregistré (-{}%)", evt.source(), evt.externalId(), deal.getDiscountPercent());
    }
}
