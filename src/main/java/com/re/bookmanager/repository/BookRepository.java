package com.re.bookmanager.repository;

import com.re.bookmanager.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BookRepository {
    private final List<Book> books = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public BookRepository() {
        books.add(new Book(idCounter.getAndIncrement(), "Basic Java Coding",   "Pham Thanh Phong",   "9781004200667", 2026, 67000));
        books.add(new Book(idCounter.getAndIncrement(), "Basic Python Coding", "Pham Long Phong",    "9781004200668", 2024, 68000));
        books.add(new Book(idCounter.getAndIncrement(), "Basic C++ Coding",    "Nguyen Thanh Phong", "9781004200669", 2025, 69000));
        books.add(new Book(idCounter.getAndIncrement(), "Basic C# Coding",     "Pham Thanh Phu",     "9781004200670", 2026, 71000));
        books.add(new Book(idCounter.getAndIncrement(), "Basic ML Coding",     "Nguyen Long Phu",    "9781004200671", 2024, 66000));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books);
    }

    public Optional<Book> findById(Long id) {
        return books.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();
    }

    public void save(Book book) {
        book.setId(idCounter.getAndIncrement());
        books.add(book);
    }

    public void update(Book updated) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(updated.getId())) {
                books.set(i, updated);
                return;
            }
        }
    }

    public void deleteById(Long id) {
        books.removeIf(b -> b.getId().equals(id));
    }

    public boolean isIsbnExists(String isbn, Long excludeId) {
        return books.stream()
                .filter(b -> excludeId == null || !b.getId().equals(excludeId))
                .anyMatch(b -> b.getIsbn().equals(isbn));
    }
}