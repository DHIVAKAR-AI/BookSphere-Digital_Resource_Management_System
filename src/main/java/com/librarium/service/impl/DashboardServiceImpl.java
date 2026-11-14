package com.librarium.service.impl;

import com.librarium.dto.DashboardStatsDTO;
import com.librarium.repository.BookRepository;
import com.librarium.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final BookRepository bookRepository;

    public DashboardServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        long totalTitles = bookRepository.count();
        int totalAvailable = bookRepository.sumAvailableCopies();
        int totalIssued = bookRepository.sumIssuedCopies();
        int totalDamaged = bookRepository.sumDamagedLostCopies();
        int totalCopies = totalAvailable + totalIssued + totalDamaged;

        return new DashboardStatsDTO(
                totalTitles,
                totalAvailable,
                totalIssued,
                totalDamaged,
                totalCopies
        );
    }
}

