package com.librarium.service.impl;

import com.librarium.dto.BookRequestDTO;
import com.librarium.dto.BookResponseDTO;
import com.librarium.entity.Book;
import com.librarium.exception.BadRequestException;
import com.librarium.exception.ResourceNotFoundException;
import com.librarium.repository.BookRepository;
import com.librarium.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAllBooks(String search, String status) {
        List<Book> books;

        if (search != null && !search.trim().isEmpty()) {
            books = bookRepository.searchBooks(search.trim());
        } else if ("available".equalsIgnoreCase(status)) {
            books = bookRepository.findByAvailableCopiesGreaterThan(0);
        } else if ("issued".equalsIgnoreCase(status)) {
            books = bookRepository.findByIssuedCopiesGreaterThan(0);
        } else if ("out".equalsIgnoreCase(status)) {
            books = bookRepository.findByAvailableCopiesEquals(0);
        } else {
            books = bookRepository.findAll();
        }

        return books.stream()
                .map(b -> BookResponseDTO.fromEntity(b, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
        return BookResponseDTO.fromEntity(book, true);
    }

    @Override
    public BookResponseDTO addBook(BookRequestDTO request) {
        Long bookId = request.getId();
        if (bookId == null) {
            bookId = bookRepository.getNextAvailableId();
        } else {
            if (bookRepository.existsById(bookId)) {
                throw new BadRequestException("Book with ID #" + bookId + " already exists.");
            }
        }

        Book book = new Book();
        book.setId(bookId);
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor() != null ? request.getAuthor().trim() : "");
        book.setGenre(request.getGenre() != null ? request.getGenre().trim() : "");
        book.setAvailableCopies(request.getCopies());
        book.setIssuedCopies(0);
        book.setDamagedLostCopies(0);

        Book saved = bookRepository.save(book);
        return BookResponseDTO.fromEntity(saved, false);
    }

    @Override
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        if (book.getIssuedCopies() > 0) {
            throw new BadRequestException("Cannot delete book \"" + book.getTitle() + "\" because " +
                    book.getIssuedCopies() + " copies are currently issued to students.");
        }

        bookRepository.delete(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllBooks(null, null);
        }
        return bookRepository.searchBooks(query.trim())
                .stream()
                .map(b -> BookResponseDTO.fromEntity(b, false))
                .collect(Collectors.toList());
    }
}

