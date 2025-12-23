package com.example.bookservice.service;

import com.example.bookservice.domain.Book;
import com.example.bookservice.repo.BookRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class that handles book-related business logic.
 */
@Service
public class BookService {

    private final BookRepository repository;
    private final PricingClient pricingClient;

    public BookService(BookRepository repository, PricingClient pricingClient) {
        this.repository = repository;
        this.pricingClient = pricingClient;
    }

    public List<Book> all() {
        return repository.findAll();
    }

    public Book create(Book newBook) {
        repository.findByTitle(newBook.getTitle()).ifPresent(existingBook -> {
            throw new IllegalArgumentException("Titre déjà existant");
        });
        return repository.save(newBook);
    }

    /**
     * Borrows a book by its ID.
     * Applies a database lock during the transaction.
     */
    @Transactional
    public BorrowResult borrow(long bookId) {
        // Acquire database lock for this operation
        Book foundBook = repository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Livre introuvable"));

        foundBook.decrementStock(); // May throw IllegalStateException
        double calculatedPrice = pricingClient.getPrice(bookId);

        return new BorrowResult(foundBook.getId(), foundBook.getTitle(), foundBook.getStock(), calculatedPrice);
    }

    public record BorrowResult(Long id, String title, int stockLeft, double price) {
    }
}
