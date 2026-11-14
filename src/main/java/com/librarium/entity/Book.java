package com.librarium.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @Column(name = "book_id")
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 255)
    private String author;

    @Column(length = 100)
    private String genre;

    @Column(nullable = false)
    private int availableCopies;

    @Column(nullable = false)
    private int issuedCopies = 0;

    @Column(nullable = false)
    private int damagedLostCopies = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("timestamp DESC")
    private List<CirculationLog> history = new ArrayList<>();

    public Book() {
    }

    public Book(Long id, String title, String author, String genre, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.availableCopies = availableCopies;
        this.issuedCopies = 0;
        this.damagedLostCopies = 0;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public int getTotalCopies() {
        return this.availableCopies + this.issuedCopies + this.damagedLostCopies;
    }

    public String getStatus() {
        if (this.availableCopies > 0) {
            return "AVAILABLE";
        } else if (this.issuedCopies > 0) {
            return "ALL_ISSUED";
        } else {
            return "OUT_OF_STOCK";
        }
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

    public List<CirculationLog> getHistory() {
        return history;
    }

    public void setHistory(List<CirculationLog> history) {
        this.history = history;
    }

    public void addHistoryLog(CirculationLog log) {
        this.history.add(log);
        log.setBook(this);
    }
}

