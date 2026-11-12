package com.bibliotech.persistence;

import com.bibliotech.model.Book;
import com.bibliotech.repository.BookStore;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Implementación de BookStore sobre PostgreSQL (perfil "postgres"). */
@Repository
@Profile("postgres")
public class PostgresBookStore implements BookStore {

    private final BookJpaRepository jpa;

    public PostgresBookStore(BookJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Book save(Book book) {
        jpa.save(new BookEntity(book.getId(), book.getTitle(), book.getAvailableCopies()));
        return book;
    }

    @Override
    public Optional<Book> findById(Long id) {
        return jpa.findById(id).map(PostgresBookStore::toDomain);
    }

    @Override
    public List<Book> findAll() {
        return jpa.findAll(Sort.by("id")).stream().map(PostgresBookStore::toDomain).toList();
    }

    private static Book toDomain(BookEntity e) {
        return new Book(e.getId(), e.getTitle(), e.getAvailableCopies());
    }
}
