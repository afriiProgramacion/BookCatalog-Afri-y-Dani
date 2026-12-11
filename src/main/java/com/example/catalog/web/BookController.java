package com.example.catalog.web;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.model.Book;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping(value = "/books", produces = MediaType.APPLICATION_JSON_VALUE)
public class BookController {

    private final List<Book> books = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @GetMapping
    public List<BookResponseDTO> list() {
        return books.stream()
            .map(this::toResponseDTO)
            .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getOne(@PathVariable Long id) {
        return books.stream()
            .filter(b -> b.getId().equals(id))
            .findFirst()
            .map(b -> ResponseEntity.ok(toResponseDTO(b)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponseDTO> create(@RequestBody BookRequestDTO request) {
        Book book = new Book(idGenerator.getAndIncrement(), request.isbn(), request.title(), request.author(), request.year());
        books.add(book);
        URI location = URI.create("/books/" + book.getId());
        return ResponseEntity.created(location).body(toResponseDTO(book));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponseDTO> update(@PathVariable Long id, @RequestBody BookRequestDTO request) {
        Optional<Book> existing = books.stream()
            .filter(b -> b.getId().equals(id))
            .findFirst();

        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Book book = existing.get();
        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setYear(request.year());

        return ResponseEntity.ok(toResponseDTO(book));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = books.removeIf(b -> b.getId().equals(id));
        if (!removed) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private BookResponseDTO toResponseDTO(Book book) {
        return new BookResponseDTO(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(), book.getYear());
    }
}