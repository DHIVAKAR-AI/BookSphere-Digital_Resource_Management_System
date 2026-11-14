package com.librarium.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BookRequestDTO {

    private Long id;

    @NotBlank(message = "Book title is required")
    private String title;

    private String author;

    private String genre;

    @NotNull(message = "Number of copies is required")
    @Min(value = 1, message = "Copies must be at least 1")
    private Integer copies;

    public BookRequestDTO() {
    }

    public BookRequestDTO(Long id, String title, String author, String genre, Integer copies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.copies = copies;
    }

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

    public Integer getCopies() {
        return copies;
    }

    public void setCopies(Integer copies) {
        this.copies = copies;
    }
}

