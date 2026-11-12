package com.bibliotech;

import com.bibliotech.model.Book;
import com.bibliotech.model.Student;
import com.bibliotech.repository.BookStore;
import com.bibliotech.repository.StudentStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Datos de ejemplo para probar la API manualmente.
 * Solo inserta lo que falta, así que al reiniciar los contenedores no pisa los datos guardados en PostgreSQL.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final StudentStore students;
    private final BookStore books;

    public DataSeeder(StudentStore students, BookStore books) {
        this.students = students;
        this.books = books;
    }

    @Override
    public void run(String... args) {
        if (students.findById(1L).isEmpty()) {
            students.save(new Student(1L, "Ana Torres"));
        }
        if (students.findById(2L).isEmpty()) {
            students.save(new Student(2L, "Luis Quispe", true)); // suspendido
        }
        if (books.findById(1L).isEmpty()) {
            books.save(new Book(1L, "Ingeniería de Software", 2));
        }
        if (books.findById(2L).isEmpty()) {
            books.save(new Book(2L, "Redes de Computadoras", 1));
        }
        if (books.findById(3L).isEmpty()) {
            books.save(new Book(3L, "Bases de Datos", 5));
        }
    }
}
