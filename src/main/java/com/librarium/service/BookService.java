package com.librarium.service;

import com.librarium.dto.BookRequestDTO;
import com.librarium.dto.BookResponseDTO;

import java.util.List;

public interface BookService {

    List<BookResponseDTO> getAllBooks(String search, String status);

    BookResponseDTO getBookById(Long id);

    BookResponseDTO addBook(BookRequestDTO request);

    void deleteBook(Long id);

    List<BookResponseDTO> searchBooks(String query);
}

