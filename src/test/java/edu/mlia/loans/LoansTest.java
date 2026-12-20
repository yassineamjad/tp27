package edu.mlia.loans;

import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class LoansTest {
    @Autowired Loans loans;
    @Test
    void serializesConcurrentBorrowOperations() throws Exception {
        long id = loans.create("Algorithmique", 5).id();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var work = new java.util.ArrayList<Future<Boolean>>();
            for (int i = 0; i < 50; i++) work.add(pool.submit(() -> {
                try {
                    return loans.borrow(id).stock() >= 0;
                } catch (Loans.OutOfStock exhausted) {
                    return false;
                }
            }));
            int successes = 0;
            for (var result : work) if (result.get(15, TimeUnit.SECONDS)) successes++;
            assertEquals(5, successes);
            assertEquals(0, loans.get(id).stock());
        }
    }
}
