package edu.mlia.loans;

import java.util.NoSuchElementException;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("!pricing")
class Loans {
    record Entry(long id, String title, int stock) {}

    private final Books repository;
    Loans(Books repository) { this.repository = repository; }

    @Transactional
    Entry create(String title, int stock) {
        return view(repository.save(new Book(title, stock)));
    }

    @Transactional(readOnly = true)
    Entry get(long id) { return view(repository.findById(id).orElseThrow(NoSuchElementException::new)); }

    @Transactional(readOnly = true)
    List<Entry> all() { return repository.findAll().stream().map(this::view).toList(); }

    @Transactional
    Entry borrow(long id) {
        var book = repository.lock(id).orElseThrow(NoSuchElementException::new);
        if (book.stock == 0) throw new OutOfStock();
        book.stock--;
        return view(book);
    }

    private Entry view(Book book) { return new Entry(book.id, book.title, book.stock); }
    static class OutOfStock extends RuntimeException {}
}
