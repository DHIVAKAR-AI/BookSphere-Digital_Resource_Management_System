package com.librarium.repository;

import com.librarium.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT COALESCE(MAX(b.id), 100) + 1 FROM Book b")
    Long getNextAvailableId();

    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(b.genre) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "CONCAT('', b.id) LIKE CONCAT('%', :q, '%')")
    List<Book> searchBooks(@Param("q") String query);

    List<Book> findByAvailableCopiesGreaterThan(int count);

    List<Book> findByIssuedCopiesGreaterThan(int count);

    List<Book> findByAvailableCopiesEquals(int count);

    @Query("SELECT COALESCE(SUM(b.availableCopies), 0) FROM Book b")
    Integer sumAvailableCopies();

    @Query("SELECT COALESCE(SUM(b.issuedCopies), 0) FROM Book b")
    Integer sumIssuedCopies();

    @Query("SELECT COALESCE(SUM(b.damagedLostCopies), 0) FROM Book b")
    Integer sumDamagedLostCopies();
}
