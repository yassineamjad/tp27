package edu.mlia.loans;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Profile("!pricing")
class Pricing {
    record Quote(BigDecimal price, String source) {}
    private final RestClient client;

    Pricing(@Value("${lab.pricing-url}") String base) {
        var timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofMillis(450));
        timeouts.setReadTimeout(Duration.ofMillis(450));
        client = RestClient.builder().baseUrl(base).requestFactory(timeouts).build();
    }

    @CircuitBreaker(name = "pricing", fallbackMethod = "fallback")
    @Retry(name = "pricing")
    public Quote quote(long id) {
        var result = client.get().uri("/api/prices/{id}", id).retrieve().body(Quote.class);
        if (result == null) throw new IllegalStateException("Réponse pricing vide.");
        return result;
    }

    Quote fallback(long id, Exception error) { return new Quote(null, "unavailable"); }
}
