package org.example.repository;

import org.example.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Kế thừa JpaRepository là đã có sẵn save/findAll/findById/existsById/deleteById
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
}
