package com.librarium.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DamageRequestDTO {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotNull(message = "Number of copies is required")
    @Min(value = 1, message = "Copies must be at least 1")
    private Integer copies;

    @NotBlank(message = "Reason is required")
    private String reason; // Damaged, Lost, Stolen, Expired, Other

    private String notes;

    public DamageRequestDTO() {
    }

    public DamageRequestDTO(Long bookId, Integer copies, String reason, String notes) {
        this.bookId = bookId;
        this.copies = copies;
        this.reason = reason;
        this.notes = notes;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Integer getCopies() {
        return copies;
    }

    public void setCopies(Integer copies) {
        this.copies = copies;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

