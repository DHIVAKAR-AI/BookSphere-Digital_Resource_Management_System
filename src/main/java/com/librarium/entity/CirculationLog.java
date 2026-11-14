package com.librarium.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "circulation_logs")
public class CirculationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CirculationType type;

    @Column(length = 150)
    private String studentName;

    @Column(length = 50)
    private String phoneNumber;

    @Column(length = 150)
    private String email;

    @Column(length = 50)
    private String returnCondition; // good, fair, poor

    @Column(length = 100)
    private String reason; // Damaged, Lost, Stolen, Expired, Other

    private int copiesAffected = 1;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public CirculationLog() {
    }

    public CirculationLog(Book book, CirculationType type, String studentName, String phoneNumber,
                          String email, String returnCondition, String reason, int copiesAffected,
                          String notes, LocalDateTime timestamp) {
        this.book = book;
        this.type = type;
        this.studentName = studentName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.returnCondition = returnCondition;
        this.reason = reason;
        this.copiesAffected = copiesAffected;
        this.notes = notes;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public CirculationType getType() {
        return type;
    }

    public void setType(CirculationType type) {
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

