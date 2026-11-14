package com.librarium.controller;

import com.librarium.dto.BookRequestDTO;
import com.librarium.dto.BookResponseDTO;
import com.librarium.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Operations for managing library books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "Get all books with optional search or status filter")
    public ResponseEntity<List<BookResponseDTO>> getAllBooks(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(bookService.getAllBooks(search, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book details and circulation history by ID")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @PostMapping
    @Operation(summary = "Add a new book to the catalog")
    public ResponseEntity<BookResponseDTO> addBook(@Valid @RequestBody BookRequestDTO request) {
        BookResponseDTO response = bookService.addBook(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book from the catalog")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Global book search across title, author, genre, or ID")
    public ResponseEntity<List<BookResponseDTO>> searchBooks(@RequestParam String query) {
        return ResponseEntity.ok(bookService.searchBooks(query));
    }
}

