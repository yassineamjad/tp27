package edu.mlia.loans;
import jakarta.persistence.*;

@Entity
@Table(name = "books")
class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false) String title;
    @Column(nullable = false) int stock;
    protected Book() {}
    Book(String title, int stock) {
        this.title = title;
        this.stock = stock;
    }
}
