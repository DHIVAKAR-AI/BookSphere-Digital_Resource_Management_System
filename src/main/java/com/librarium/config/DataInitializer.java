package com.librarium.config;

import com.librarium.entity.Book;
import com.librarium.entity.CirculationLog;
import com.librarium.entity.CirculationType;
import com.librarium.entity.User;
import com.librarium.repository.BookRepository;
import com.librarium.repository.CirculationLogRepository;
import com.librarium.repository.UserRepository;
import com.librarium.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final BookRepository bookRepository;
    private final CirculationLogRepository circulationLogRepository;
    private final UserRepository userRepository;

    public DataInitializer(BookRepository bookRepository,
                           CirculationLogRepository circulationLogRepository,
                           UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.circulationLogRepository = circulationLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedBooksAndCirculation();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        log.info("Seeding default authentication user accounts...");

        // Librarian Admin Account
        User admin = new User(
                "admin",
                "admin@librarium.local",
                PasswordUtil.hashPassword("admin123"),
                "Eleanor Vance (Head Librarian)",
                "LIBRARIAN"
        );
        userRepository.save(admin);

        // Student Account
        User student = new User(
                "student",
                "student@librarium.local",
                PasswordUtil.hashPassword("student123"),
                "Arjun Sharma",
                "STUDENT"
        );
        userRepository.save(student);

        log.info("Default user accounts seeded: admin (Librarian) and student (Student).");
    }

    private void seedBooksAndCirculation() {
        if (bookRepository.count() > 0) {
            log.info("Database already contains books, skipping seed initialization.");
            return;
        }

        log.info("Seeding initial library catalog and circulation data...");

        // Book 101
        Book b1 = new Book(101L, "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 4);
        b1.setIssuedCopies(2);
        b1.setDamagedLostCopies(1);
        bookRepository.save(b1);

        CirculationLog l1 = new CirculationLog(
                b1, CirculationType.ISSUED, "Arjun Sharma", "9876543210", "", "", "", 1, "",
                LocalDateTime.now().minusDays(7)
        );
        CirculationLog l2 = new CirculationLog(
                b1, CirculationType.RETURNED, "Priya Nair", "", "", "good", "", 1, "",
                LocalDateTime.now().minusDays(3)
        );
        circulationLogRepository.save(l1);
        circulationLogRepository.save(l2);

        // Book 102
        Book b2 = new Book(102L, "Clean Code", "Robert C. Martin", "Technology", 2);
        b2.setIssuedCopies(3);
        b2.setDamagedLostCopies(0);
        bookRepository.save(b2);

        CirculationLog l3 = new CirculationLog(
                b2, CirculationType.ISSUED, "Kavya Reddy", "9123456789", "kavya@mail.com", "", "", 1, "",
                LocalDateTime.now().minusDays(2)
        );
        circulationLogRepository.save(l3);

        // Book 103
        Book b3 = new Book(103L, "Sapiens", "Yuval Noah Harari", "History", 5);
        b3.setIssuedCopies(0);
        b3.setDamagedLostCopies(0);
        bookRepository.save(b3);

        // Book 104
        Book b4 = new Book(104L, "Atomic Habits", "James Clear", "Non-Fiction", 0);
        b4.setIssuedCopies(3);
        b4.setDamagedLostCopies(1);
        bookRepository.save(b4);

        CirculationLog l4 = new CirculationLog(
                b4, CirculationType.ISSUED, "Rahul Kumar", "9988776655", "", "", "", 1, "",
                LocalDateTime.now().minusDays(1)
        );
        CirculationLog l5 = new CirculationLog(
                b4, CirculationType.DAMAGED, "", "", "", "", "Damaged", 1, "Water damage",
                LocalDateTime.now().minusDays(5)
        );
        circulationLogRepository.save(l4);
        circulationLogRepository.save(l5);

        log.info("Librarium sample data seeded successfully: 4 books, 5 circulation events.");
    }
}
