package com.librarium.dto;

import com.librarium.entity.Book;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class BookResponseDTO {

    private Long id;
    private String title;
    private String author;
    private String genre;
    private int availableCopies;
    private int issuedCopies;
    private int damagedLostCopies;
    private int totalCopies;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CirculationLogDTO> history;

    public BookResponseDTO() {
    }

    public static BookResponseDTO fromEntity(Book book, boolean includeHistory) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setGenre(book.getGenre());
        dto.setAvailableCopies(book.getAvailableCopies());
        dto.setIssuedCopies(book.getIssuedCopies());
        dto.setDamagedLostCopies(book.getDamagedLostCopies());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setStatus(book.getStatus());
        dto.setCreatedAt(book.getCreatedAt());
        dto.setUpdatedAt(book.getUpdatedAt());
        if (includeHistory && book.getHistory() != null) {
            dto.setHistory(book.getHistory().stream()
                    .map(CirculationLogDTO::fromEntity)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public int getIssuedCopies() {
        return issuedCopies;
    }

    public void setIssuedCopies(int issuedCopies) {
        this.issuedCopies = issuedCopies;
    }

    public int getDamagedLostCopies() {
        return damagedLostCopies;
    }

    public void setDamagedLostCopies(int damagedLostCopies) {
        this.damagedLostCopies = damagedLostCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<CirculationLogDTO> getHistory() {
        return history;
    }

    public void setHistory(List<CirculationLogDTO> history) {
        this.history = history;
    }
}

