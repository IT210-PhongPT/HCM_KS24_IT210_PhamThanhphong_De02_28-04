package com.re.bookmanager.service;

import com.re.bookmanager.model.Book;
import com.re.bookmanager.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAll(String keyword, String sortField, String sortDir) {
        List<Book> list = search(keyword);
        sort(list, sortField, sortDir);
        return list;
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    public void save(Book book) {
        bookRepository.save(book);
    }

    public void update(Book book) {
        bookRepository.update(book);
    }

    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public boolean isIsbnExists(String isbn, Long excludeId) {
        return bookRepository.isIsbnExists(isbn, excludeId);
    }

    private List<Book> search(String keyword) {
        List<Book> all = bookRepository.findAll();

        if (keyword == null || keyword.trim().isEmpty()) return all;

        String kw = keyword.trim().toLowerCase();

        return all.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(kw) || b.getAuthor().toLowerCase().contains(kw))
                .toList();
    }

    private void sort(List<Book> list, String sortField, String sortDir) {
        if (sortField == null || sortField.isEmpty()) return;

        Comparator<Book> cmp = switch (sortField) {
            case "title" -> Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER);
            case "publicationYear" -> Comparator.comparing(Book::getPublicationYear);
            case "price" -> Comparator.comparing(Book::getPrice);
            default -> null;
        };

        if (cmp == null) return;
        if ("desc".equalsIgnoreCase(sortDir)) cmp = cmp.reversed();
        list.sort(cmp);
    }
}
