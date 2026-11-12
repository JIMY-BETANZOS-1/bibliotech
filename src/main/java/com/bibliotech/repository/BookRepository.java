package com.bibliotech.repository;

import com.bibliotech.model.Book;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Almacenamiento en memoria: se usa en las pruebas y cuando no está activo el perfil "postgres". */
@Repository
@Profile("!postgres")
public class BookRepository implements BookStore {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();

    @Override
    public Book save(Book book) {
        books.put(book.getId(), book);
        return book;
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> findAll() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }
}
