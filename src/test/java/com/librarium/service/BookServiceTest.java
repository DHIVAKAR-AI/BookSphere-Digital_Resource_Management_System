package com.librarium.service;

import com.librarium.dto.BookRequestDTO;
import com.librarium.dto.BookResponseDTO;
import com.librarium.entity.Book;
import com.librarium.exception.BadRequestException;
import com.librarium.exception.ResourceNotFoundException;
import com.librarium.repository.BookRepository;
import com.librarium.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book(101L, "Test Driven Development", "Kent Beck", "Technology", 5);
    }

    @Test
    @DisplayName("Should return book when ID exists")
    void testGetBookById_Success() {
        when(bookRepository.findById(101L)).thenReturn(Optional.of(sampleBook));

        BookResponseDTO result = bookService.getBookById(101L);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals("Test Driven Development", result.getTitle());
        assertEquals("Kent Beck", result.getAuthor());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when book does not exist")
    void testGetBookById_NotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(999L));
    }

    @Test
    @DisplayName("Should add new book successfully")
    void testAddBook_Success() {
        BookRequestDTO request = new BookRequestDTO(201L, "Design Patterns", "GoF", "Technology", 3);
        when(bookRepository.existsById(201L)).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponseDTO result = bookService.addBook(request);

        assertNotNull(result);
        assertEquals(201L, result.getId());
        assertEquals("Design Patterns", result.getTitle());
        assertEquals(3, result.getAvailableCopies());
    }

    @Test
    @DisplayName("Should throw BadRequestException if book ID already exists")
    void testAddBook_DuplicateId() {
        BookRequestDTO request = new BookRequestDTO(101L, "Duplicate Book", "Author", "Fiction", 2);
        when(bookRepository.existsById(101L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> bookService.addBook(request));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("Should prevent deleting book if issued copies exist")
    void testDeleteBook_WithIssuedCopies() {
        sampleBook.setIssuedCopies(2);
        when(bookRepository.findById(101L)).thenReturn(Optional.of(sampleBook));

        assertThrows(BadRequestException.class, () -> bookService.deleteBook(101L));
        verify(bookRepository, never()).delete(any(Book.class));
    }
}

