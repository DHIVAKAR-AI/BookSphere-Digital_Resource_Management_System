package com.librarium.dto;

import com.librarium.entity.CirculationLog;
import java.time.LocalDateTime;

public class CirculationLogDTO {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String type;
    private String studentName;
    private String phoneNumber;
    private String email;
    private String returnCondition;
    private String reason;
    private int copiesAffected;
    private String notes;
    private LocalDateTime timestamp;

    public CirculationLogDTO() {
    }

    public static CirculationLogDTO fromEntity(CirculationLog log) {
        CirculationLogDTO dto = new CirculationLogDTO();
        dto.setId(log.getId());
        if (log.getBook() != null) {
            dto.setBookId(log.getBook().getId());
            dto.setBookTitle(log.getBook().getTitle());
        }
        dto.setType(log.getType().name());
        dto.setStudentName(log.getStudentName());
        dto.setPhoneNumber(log.getPhoneNumber());
        dto.setEmail(log.getEmail());
        dto.setReturnCondition(log.getReturnCondition());
        dto.setReason(log.getReason());
        dto.setCopiesAffected(log.getCopiesAffected());
        dto.setNotes(log.getNotes());
        dto.setTimestamp(log.getTimestamp());
        return dto;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getCopiesAffected() {
        return copiesAffected;
    }

    public void setCopiesAffected(int copiesAffected) {
        this.copiesAffected = copiesAffected;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

