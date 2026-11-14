package com.librarium.dto;

import jakarta.validation.constraints.NotNull;

public class ReturnRequestDTO {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    private String studentName;

    private String condition = "good"; // good, fair, poor

    private String notes;

    public ReturnRequestDTO() {
    }

    public ReturnRequestDTO(Long bookId, String studentName, String condition, String notes) {
        this.bookId = bookId;
        this.studentName = studentName;
        this.condition = condition;
        this.notes = notes;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

