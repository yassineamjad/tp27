package edu.mlia.loans;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!pricing")
class BookController {
    record NewBook(@NotBlank @Size(max = 200) String title, @Min(0) int stock) {}
    record Details(Loans.Entry book, Pricing.Quote pricing) {}

    private final Loans service;
    private final Pricing pricing;
    private final String instance;

    BookController(Loans service, Pricing pricing, @Value("${lab.instance}") String instance) {
        this.service = service;
        this.pricing = pricing;
        this.instance = instance;
    }

    @GetMapping("/api/books")
    List<Loans.Entry> list() { return service.all(); }

    @PostMapping("/api/books")
    @ResponseStatus(HttpStatus.CREATED)
    Loans.Entry create(@Valid @RequestBody NewBook input) { return service.create(input.title(), input.stock()); }

    @GetMapping("/api/books/{id}")
    Details get(@PathVariable long id) { return new Details(service.get(id), pricing.quote(id)); }

    @PostMapping("/api/books/{id}/borrow")
    Loans.Entry borrow(@PathVariable long id) { return service.borrow(id); }

    @GetMapping("/api/debug/instance")
    Map<String,String> instance() { return Map.of("instance", instance); }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound() { return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,"Livre introuvable."); }

    @ExceptionHandler(Loans.OutOfStock.class)
    ProblemDetail exhausted() { return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Stock épuisé."); }
}
