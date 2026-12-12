package fr.dealhunter.ingestion.job;

import fr.dealhunter.ingestion.IngestionProperties;
import fr.dealhunter.ingestion.event.DealDetectedEvent;
import fr.dealhunter.ingestion.provider.DealProvider;
import fr.dealhunter.ingestion.provider.RawProduct;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class DealIngestionJob {

    private static final Logger log = LoggerFactory.getLogger(DealIngestionJob.class);

    private final List<DealProvider> providers;
    private final KafkaTemplate<String, DealDetectedEvent> kafka;
    private final IngestionProperties props;
    private final MeterRegistry metrics;

    public DealIngestionJob(List<DealProvider> providers, KafkaTemplate<String, DealDetectedEvent> kafka,
                            IngestionProperties props, MeterRegistry metrics) {
        this.providers = providers;
        this.kafka = kafka;
        this.props = props;
        this.metrics = metrics;
    }

    @Scheduled(initialDelayString = "PT10S", fixedDelayString = "${dealhunter.ingestion.interval:PT5M}")
    public void run() {
        for (DealProvider provider : providers) {
            try {
                ingest(provider);
            } catch (Exception e) {
                // un partenaire en panne ne doit pas bloquer les autres
                log.error("Échec ingestion source={}", provider.source(), e);
                metrics.counter("dealhunter.ingestion.errors", "source", provider.source()).increment();
            }
        }
    }

    private void ingest(DealProvider provider) {
        Instant now = Instant.now();
        List<RawProduct> deals = provider.fetchProducts().stream()
                .filter(p -> p.discountPercent() >= props.minDiscountPercent())
                .toList();

        for (RawProduct p : deals) {
            var evt = new DealDetectedEvent(provider.source(), p.externalId(), p.title(), p.imageUrl(),
                    p.affiliateUrl(), p.category(), p.originalPrice(), p.currentPrice(), p.currency(), now);
            // clé = source:externalId → tous les événements d'un même produit vont dans la même partition (ordre garanti)
            kafka.send(props.topic(), provider.source() + ":" + p.externalId(), evt);
        }
        metrics.counter("dealhunter.ingestion.published", "source", provider.source()).increment(deals.size());
        log.info("source={} : {} bons plans publiés", provider.source(), deals.size());
    }
}
