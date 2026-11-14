package com.librarium.service.impl;

import com.librarium.dto.CirculationLogDTO;
import com.librarium.dto.DamageRequestDTO;
import com.librarium.dto.IssueRequestDTO;
import com.librarium.dto.ReturnRequestDTO;
import com.librarium.entity.Book;
import com.librarium.entity.CirculationLog;
import com.librarium.entity.CirculationType;
import com.librarium.exception.BadRequestException;
import com.librarium.exception.InsufficientCopiesException;
import com.librarium.exception.ResourceNotFoundException;
import com.librarium.repository.BookRepository;
import com.librarium.repository.CirculationLogRepository;
import com.librarium.service.CirculationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CirculationServiceImpl implements CirculationService {

    private final BookRepository bookRepository;
    private final CirculationLogRepository circulationLogRepository;

    public CirculationServiceImpl(BookRepository bookRepository, CirculationLogRepository circulationLogRepository) {
        this.bookRepository = bookRepository;
        this.circulationLogRepository = circulationLogRepository;
    }

    @Override
    public CirculationLogDTO issueBook(IssueRequestDTO request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + request.getBookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new InsufficientCopiesException("No copies available for book \"" + book.getTitle() + "\".");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setIssuedCopies(book.getIssuedCopies() + 1);
        bookRepository.save(book);

        CirculationLog log = new CirculationLog(
                book,
                CirculationType.ISSUED,
                request.getStudentName().trim(),
                request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null,
                request.getEmail() != null ? request.getEmail().trim() : null,
                null,
                null,
                1,
                null,
                LocalDateTime.now()
        );

        CirculationLog savedLog = circulationLogRepository.save(log);
        return CirculationLogDTO.fromEntity(savedLog);
    }

    @Override
    public CirculationLogDTO returnBook(ReturnRequestDTO request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + request.getBookId()));

        if (book.getIssuedCopies() <= 0) {
            throw new BadRequestException("No issued copies are currently on loan for book \"" + book.getTitle() + "\".");
        }

        book.setAvailableCopies(book.getAvailableCopies() + 1);
        book.setIssuedCopies(book.getIssuedCopies() - 1);
        bookRepository.save(book);

        String condition = request.getCondition() != null && !request.getCondition().trim().isEmpty()
                ? request.getCondition().trim().toLowerCase()
                : "good";

        CirculationLog log = new CirculationLog(
                book,
                CirculationType.RETURNED,
                request.getStudentName() != null ? request.getStudentName().trim() : null,
                null,
                null,
                condition,
                null,
                1,
                request.getNotes() != null ? request.getNotes().trim() : null,
                LocalDateTime.now()
        );

        CirculationLog savedLog = circulationLogRepository.save(log);
        return CirculationLogDTO.fromEntity(savedLog);
    }

    @Override
    public CirculationLogDTO markDamaged(DamageRequestDTO request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + request.getBookId()));

        int count = request.getCopies();
        if (count > book.getAvailableCopies()) {
            throw new InsufficientCopiesException("Cannot mark " + count + " copies as damaged/lost. Only " +
                    book.getAvailableCopies() + " available copies exist for \"" + book.getTitle() + "\".");
        }

        book.setAvailableCopies(book.getAvailableCopies() - count);
        book.setDamagedLostCopies(book.getDamagedLostCopies() + count);
        bookRepository.save(book);

        CirculationLog log = new CirculationLog(
                book,
                CirculationType.DAMAGED,
                null,
                null,
                null,
                null,
                request.getReason().trim(),
                count,
                request.getNotes() != null ? request.getNotes().trim() : null,
                LocalDateTime.now()
        );

        CirculationLog savedLog = circulationLogRepository.save(log);
        return CirculationLogDTO.fromEntity(savedLog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CirculationLogDTO> getCirculationHistory(CirculationType type, String query) {
        String cleanQuery = query != null ? query.trim() : null;
        List<CirculationLog> logs = circulationLogRepository.filterLogs(type, cleanQuery);
        return logs.stream()
                .map(CirculationLogDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CirculationLogDTO> getRecentLogs(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return circulationLogRepository.findRecentLogs(PageRequest.of(0, safeLimit))
                .stream()
                .map(CirculationLogDTO::fromEntity)
                .collect(Collectors.toList());
    }
}

