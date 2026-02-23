package com.library.management.mapper;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.model.Loan;
import com.library.management.model.LoanStatus;
import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * LoanMapperのユニットテスト
 */
@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:application-test.properties")
class LoanMapperTest {

    @Autowired
    private LoanMapper loanMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private PatronMapper patronMapper;

    private Book testBook1;
    private Book testBook2;
    private Patron testPatron1;
    private Patron testPatron2;
    private Loan testLoan1;
    private Loan testLoan2;
    private Loan testLoan3;

    @BeforeEach
    void setUp() {
        // テスト用の蔵書を作成
        testBook1 = createTestBook("Javaプログラミング入門", "田中太郎");
        testBook2 = createTestBook("Spring Boot実践ガイド", "佐藤花子");
        bookMapper.insert(testBook1);
        bookMapper.insert(testBook2);

        // テスト用の利用者を作成
        testPatron1 = createTestPatron("山田太郎", "yamada@example.com");
        testPatron2 = createTestPatron("佐藤花子", "sato@example.com");
        patronMapper.insert(testPatron1);
        patronMapper.insert(testPatron2);

        // テスト用の貸出記録を作成
        testLoan1 = createTestLoan(testBook1.getId(), testPatron1.getId(), LocalDate.now().minusDays(7), LocalDate.now().plusDays(7));
        testLoan2 = createTestLoan(testBook2.getId(), testPatron2.getId(), LocalDate.now().minusDays(14), LocalDate.now().minusDays(1)); // 延滞
        testLoan3 = createTestLoan(testBook1.getId(), testPatron2.getId(), LocalDate.now().minusDays(30), LocalDate.now().minusDays(16));
        testLoan3.setReturnDate(LocalDate.now().minusDays(15));
        testLoan3.setStatus(LoanStatus.RETURNED);
    }

    private Book createTestBook(String title, String author) {
        Book book = new Book();
        book.setId(UUID.randomUUID());
        book.setTitle(title);
        book.setAuthor(author);
        book.setStatus(BookStatus.AVAILABLE);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        return book;
    }

    private Patron createTestPatron(String name, String contact) {
        Patron patron = new Patron();
        patron.setId(UUID.randomUUID());
        patron.setName(name);
        patron.setContact(contact);
        patron.setStatus(PatronStatus.ACTIVE);
        patron.setCreatedAt(LocalDateTime.now());
        patron.setUpdatedAt(LocalDateTime.now());
        return patron;
    }

    private Loan createTestLoan(UUID bookId, UUID patronId, LocalDate loanDate, LocalDate dueDate) {
        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setBookId(bookId);
        loan.setPatronId(patronId);
        loan.setLoanDate(loanDate);
        loan.setDueDate(dueDate);
        loan.setStatus(LoanStatus.ACTIVE);
        return loan;
    }

    @Test
    void testInsertAndSelectById() {
        // Given
        Loan loan = testLoan1;

        // When
        loanMapper.insert(loan);
        Loan retrieved = loanMapper.selectById(loan.getId());

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getId()).isEqualTo(loan.getId());
        assertThat(retrieved.getBookId()).isEqualTo(loan.getBookId());
        assertThat(retrieved.getPatronId()).isEqualTo(loan.getPatronId());
        assertThat(retrieved.getLoanDate()).isEqualTo(loan.getLoanDate());
        assertThat(retrieved.getDueDate()).isEqualTo(loan.getDueDate());
        assertThat(retrieved.getStatus()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void testSelectByIdNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        // When
        Loan retrieved = loanMapper.selectById(nonExistentId);

        // Then
        assertThat(retrieved).isNull();
    }

    @Test
    void testUpdate() {
        // Given
        loanMapper.insert(testLoan1);
        testLoan1.setReturnDate(LocalDate.now());
        testLoan1.setStatus(LoanStatus.RETURNED);
        testLoan1.setOverdueDays(0);

        // When
        loanMapper.update(testLoan1);
        Loan updated = loanMapper.selectById(testLoan1.getId());

        // Then
        assertThat(updated.getReturnDate()).isEqualTo(LocalDate.now());
        assertThat(updated.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(updated.getOverdueDays()).isEqualTo(0);
    }

    @Test
    void testSelectByBookId() {
        // Given
        loanMapper.insert(testLoan1);
        loanMapper.insert(testLoan3); // 同じ蔵書

        // When
        List<Loan> loans = loanMapper.selectByBookId(testBook1.getId());

        // Then
        assertThat(loans).hasSize(2);
        assertThat(loans).extracting(Loan::getBookId)
                .containsOnly(testBook1.getId());
    }

    @Test
    void testSelectByPatronId() {
        // Given
        loanMapper.insert(testLoan1);
        loanMapper.insert(testLoan2); // 同じ利用者

        // When
        List<Loan> loans = loanMapper.selectByPatronId(testPatron2.getId());

        // Then
        assertThat(loans).hasSize(1);
        assertThat(loans.get(0).getPatronId()).isEqualTo(testPatron2.getId());
    }

    @Test
    void testSelectByStatus() {
        // Given
        loanMapper.insert(testLoan1); // ACTIVE
        loanMapper.insert(testLoan2); // ACTIVE
        loanMapper.insert(testLoan3); // RETURNED

        // When
        List<Loan> activeLoans = loanMapper.selectByStatus(LoanStatus.ACTIVE);
        List<Loan> returnedLoans = loanMapper.selectByStatus(LoanStatus.RETURNED);

        // Then
        assertThat(activeLoans).hasSize(2);
        assertThat(returnedLoans).hasSize(1);
    }

    @Test
    void testSelectByPatronIdAndStatus() {
        // Given
        loanMapper.insert(testLoan1); // patron1, ACTIVE
        loanMapper.insert(testLoan2); // patron2, ACTIVE
        loanMapper.insert(testLoan3); // patron2, RETURNED

        // When
        List<Loan> patron2ActiveLoans = loanMapper.selectByPatronIdAndStatus(testPatron2.getId(), LoanStatus.ACTIVE);
        List<Loan> patron2ReturnedLoans = loanMapper.selectByPatronIdAndStatus(testPatron2.getId(), LoanStatus.RETURNED);

        // Then
        assertThat(patron2ActiveLoans).hasSize(1);
        assertThat(patron2ReturnedLoans).hasSize(1);
    }

    @Test
    void testSelectByIdWithDetails() {
        // Given
        loanMapper.insert(testLoan1);

        // When
        Loan loanWithDetails = loanMapper.selectByIdWithDetails(testLoan1.getId());

        // Then
        assertThat(loanWithDetails).isNotNull();
        assertThat(loanWithDetails.getBook()).isNotNull();
        assertThat(loanWithDetails.getBook().getTitle()).isEqualTo("Javaプログラミング入門");
        assertThat(loanWithDetails.getPatron()).isNotNull();
        assertThat(loanWithDetails.getPatron().getName()).isEqualTo("山田太郎");
    }

    @Test
    void testSelectByStatusWithDetails() {
        // Given
        loanMapper.insert(testLoan1);
        loanMapper.insert(testLoan2);

        // When
        List<Loan> activeLoansWithDetails = loanMapper.selectByStatusWithDetails(LoanStatus.ACTIVE);

        // Then
        assertThat(activeLoansWithDetails).hasSize(2);
        for (Loan loan : activeLoansWithDetails) {
            assertThat(loan.getBook()).isNotNull();
            assertThat(loan.getPatron()).isNotNull();
        }
    }

    @Test
    void testSelectByPatronIdWithDetails() {
        // Given
        loanMapper.insert(testLoan1);
        loanMapper.insert(testLoan2);

        // When
        List<Loan> patron2LoansWithDetails = loanMapper.selectByPatronIdWithDetails(testPatron2.getId());

        // Then
        assertThat(patron2LoansWithDetails).hasSize(1);
        assertThat(patron2LoansWithDetails.get(0).getBook()).isNotNull();
        assertThat(patron2LoansWithDetails.get(0).getPatron()).isNotNull();
        assertThat(patron2LoansWithDetails.get(0).getPatron().getName()).isEqualTo("佐藤花子");
    }

    @Test
    void testCountByPatronIdAndStatus() {
        // Given
        loanMapper.insert(testLoan1); // patron1, ACTIVE
        loanMapper.insert(testLoan2); // patron2, ACTIVE
        loanMapper.insert(testLoan3); // patron2, RETURNED

        // When
        long patron1ActiveCount = loanMapper.countByPatronIdAndStatus(testPatron1.getId(), LoanStatus.ACTIVE);
        long patron2ActiveCount = loanMapper.countByPatronIdAndStatus(testPatron2.getId(), LoanStatus.ACTIVE);
        long patron2ReturnedCount = loanMapper.countByPatronIdAndStatus(testPatron2.getId(), LoanStatus.RETURNED);

        // Then
        assertThat(patron1ActiveCount).isEqualTo(1);
        assertThat(patron2ActiveCount).isEqualTo(1);
        assertThat(patron2ReturnedCount).isEqualTo(1);
    }

    @Test
    void testSelectOverdueLoans() {
        // Given
        loanMapper.insert(testLoan1); // 延滞なし
        loanMapper.insert(testLoan2); // 延滞あり

        // When
        List<Loan> overdueLoans = loanMapper.selectOverdueLoans(LocalDate.now());

        // Then
        assertThat(overdueLoans).hasSize(1);
        assertThat(overdueLoans.get(0).getId()).isEqualTo(testLoan2.getId());
    }

    @Test
    void testCountOverdueLoans() {
        // Given
        loanMapper.insert(testLoan1); // 延滞なし
        loanMapper.insert(testLoan2); // 延滞あり

        // When
        long overdueCount = loanMapper.countOverdueLoans(LocalDate.now());

        // Then
        assertThat(overdueCount).isEqualTo(1);
    }

    @Test
    void testSelectLoansByDateRange() {
        // Given
        loanMapper.insert(testLoan1); // 7日前
        loanMapper.insert(testLoan2); // 14日前
        loanMapper.insert(testLoan3); // 30日前

        // When
        List<Loan> recentLoans = loanMapper.selectLoansByDateRange(
                LocalDate.now().minusDays(10), 
                LocalDate.now()
        );

        // Then
        assertThat(recentLoans).hasSize(1);
        assertThat(recentLoans.get(0).getId()).isEqualTo(testLoan1.getId());
    }

    @Test
    void testSelectReturnsByDateRange() {
        // Given
        loanMapper.insert(testLoan3); // 返却済み

        // When
        List<Loan> returns = loanMapper.selectReturnsByDateRange(
                LocalDate.now().minusDays(20), 
                LocalDate.now().minusDays(10)
        );

        // Then
        assertThat(returns).hasSize(1);
        assertThat(returns.get(0).getId()).isEqualTo(testLoan3.getId());
        assertThat(returns.get(0).getReturnDate()).isNotNull();
    }

    @Test
    void testEmptyResults() {
        // Given - データなし

        // When
        List<Loan> loans = loanMapper.selectByStatus(LoanStatus.ACTIVE);
        long count = loanMapper.countOverdueLoans(LocalDate.now());

        // Then
        assertThat(loans).isEmpty();
        assertThat(count).isEqualTo(0);
    }
}