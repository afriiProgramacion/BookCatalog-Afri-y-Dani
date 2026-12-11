package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.exception.BookNotFoundException;
import com.example.catalog.model.Book;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {

    private final List<Book> books = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<BookResponseDTO> list() {
        return books.stream()
            .map(this::toResponseDTO)
            .toList();
    }

    public BookResponseDTO getOne(Long id) {
        return toResponseDTO(findById(id));
    }

    public BookResponseDTO create(BookRequestDTO request) {
        Book book = new Book(idGenerator.getAndIncrement(), request.isbn(), request.title(), request.author(), request.year());
        books.add(book);
        return toResponseDTO(book);
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        Book book = findById(id);
        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setYear(request.year());
        return toResponseDTO(book);
    }

    public void delete(Long id) {
        Book book = findById(id);
        books.remove(book);
    }

    private Book findById(Long id) {
        return books.stream()
            .filter(b -> b.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new BookNotFoundException(id));
    }

    private BookResponseDTO toResponseDTO(Book book) {
        return new BookResponseDTO(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(), book.getYear());
    }
}
