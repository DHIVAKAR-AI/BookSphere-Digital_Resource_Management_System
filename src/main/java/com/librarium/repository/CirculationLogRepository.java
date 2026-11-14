package com.librarium.repository;

import com.librarium.entity.CirculationLog;
import com.librarium.entity.CirculationType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CirculationLogRepository extends JpaRepository<CirculationLog, Long> {

    List<CirculationLog> findAllByOrderByTimestampDesc();

    List<CirculationLog> findByTypeOrderByTimestampDesc(CirculationType type);

    List<CirculationLog> findByBookIdOrderByTimestampDesc(Long bookId);

    @Query("SELECT l FROM CirculationLog l ORDER BY l.timestamp DESC")
    List<CirculationLog> findRecentLogs(Pageable pageable);

    @Query("SELECT l FROM CirculationLog l WHERE " +
           "(:type IS NULL OR l.type = :type) AND " +
           "(:q IS NULL OR :q = '' OR " +
           "LOWER(l.book.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(l.studentName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "CONCAT('', l.book.id) LIKE CONCAT('%', :q, '%')) " +
           "ORDER BY l.timestamp DESC")
    List<CirculationLog> filterLogs(@Param("type") CirculationType type, @Param("q") String query);
}
