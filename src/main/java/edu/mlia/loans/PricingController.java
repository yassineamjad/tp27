package edu.mlia.loans;
import java.math.BigDecimal;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("pricing")
class PricingController {
    record Quote(BigDecimal price, String source) {}
    @GetMapping("/api/prices/{id}")
    Quote price(@PathVariable long id) {
        return new Quote(BigDecimal.valueOf(15 + Math.floorMod(id, 10)), "pricing-service");
    }
}
