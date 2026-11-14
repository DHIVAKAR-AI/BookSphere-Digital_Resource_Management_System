package com.librarium.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IssueRequestDTO {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotBlank(message = "Student name is required")
    private String studentName;

    private String phoneNumber;

    private String email;

    public IssueRequestDTO() {
    }

    public IssueRequestDTO(Long bookId, String studentName, String phoneNumber, String email) {
        this.bookId = bookId;
        this.studentName = studentName;
        this.phoneNumber = phoneNumber;
        this.email = email;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

