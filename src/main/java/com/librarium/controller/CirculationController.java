package com.librarium.controller;

import com.librarium.dto.CirculationLogDTO;
import com.librarium.dto.DamageRequestDTO;
import com.librarium.dto.IssueRequestDTO;
import com.librarium.dto.ReturnRequestDTO;
import com.librarium.entity.CirculationType;
import com.librarium.service.CirculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/circulation")
@Tag(name = "Circulation", description = "Operations for issuing, returning, and managing book circulation")
public class CirculationController {

    private final CirculationService circulationService;

    public CirculationController(CirculationService circulationService) {
        this.circulationService = circulationService;
    }

    @PostMapping("/issue")
    @Operation(summary = "Issue a book to a student")
    public ResponseEntity<CirculationLogDTO> issueBook(@Valid @RequestBody IssueRequestDTO request) {
        CirculationLogDTO result = circulationService.issueBook(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PostMapping("/return")
    @Operation(summary = "Return an issued book")
    public ResponseEntity<CirculationLogDTO> returnBook(@Valid @RequestBody ReturnRequestDTO request) {
        CirculationLogDTO result = circulationService.returnBook(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PostMapping("/damage")
    @Operation(summary = "Mark copies as damaged or lost")
    public ResponseEntity<CirculationLogDTO> markDamaged(@Valid @RequestBody DamageRequestDTO request) {
        CirculationLogDTO result = circulationService.markDamaged(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping("/history")
    @Operation(summary = "Retrieve circulation logs with optional type and search filtering")
    public ResponseEntity<List<CirculationLogDTO>> getCirculationHistory(
            @RequestParam(required = false) CirculationType type,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(circulationService.getCirculationHistory(type, query));
    }

    @GetMapping("/recent")
    @Operation(summary = "Retrieve recent circulation events")
    public ResponseEntity<List<CirculationLogDTO>> getRecentLogs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(circulationService.getRecentLogs(limit));
    }
}

