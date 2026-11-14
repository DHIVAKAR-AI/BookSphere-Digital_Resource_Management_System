package com.librarium.service;

import com.librarium.dto.CirculationLogDTO;
import com.librarium.dto.DamageRequestDTO;
import com.librarium.dto.IssueRequestDTO;
import com.librarium.dto.ReturnRequestDTO;
import com.librarium.entity.CirculationType;

import java.util.List;

public interface CirculationService {

    CirculationLogDTO issueBook(IssueRequestDTO request);

    CirculationLogDTO returnBook(ReturnRequestDTO request);

    CirculationLogDTO markDamaged(DamageRequestDTO request);

    List<CirculationLogDTO> getCirculationHistory(CirculationType type, String query);

    List<CirculationLogDTO> getRecentLogs(int limit);
}

