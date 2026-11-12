package com.bibliotech.repository;

import com.bibliotech.model.Book;

import java.util.List;
import java.util.Optional;

/** Contrato de almacenamiento de libros (memoria o PostgreSQL). */
public interface BookStore {

    Book save(Book book);

    Optional<Book> findById(Long id);

    List<Book> findAll();
}
