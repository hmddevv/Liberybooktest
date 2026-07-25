package org.example.service;

import org.example.entity.Book;
import org.example.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    public Book create(Book book) {
        // Bỏ id client gửi lên để JPA tự sinh, tránh ghi đè nhầm sách đang có
        book.setId(null);
        return bookRepository.save(book);
    }

    // Trả Optional rỗng khi không tìm thấy id, để Controller phản hồi 404
    public Optional<Book> update(Long id, Book newData) {
        return bookRepository.findById(id).map(existing -> {
            existing.setTitle(newData.getTitle());
            existing.setAuthor(newData.getAuthor());
            existing.setPrice(newData.getPrice());
            return bookRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }
}
