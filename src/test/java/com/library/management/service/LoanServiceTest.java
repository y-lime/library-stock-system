package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    
    @Mock
    private LoanMapper loanMapper;
    
    @Mock
    private BookMapper bookMapper;
    
    @Mock
    private PatronMapper patronMapper;
    
    @Mock
    private ConfigService configService;
    
    @InjectMocks
    private LoanService loanService;
    
    private Book availableBook;
    private Book loanedBook;
    private Patron activePatron;
    private Patron inactivePatron;
    private SystemConfig systemConfig;
    
    @BeforeEach
    void setUp() {
        // 利用可能な蔵書
        availableBook = new Book();
        availableBook.setId(UUID.randomUUID());
        availableBook.setTitle("Test Book");
        availableBook.setAuthor("Test Author");
        availableBook.setStatus(BookStatus.AVAILABLE);
        
        // 貸出中の蔵書
        loanedBook = new Book();
        loanedBook.setId(UUID.randomUUID());
        loanedBook.setTitle("Loaned Book");
        loanedBook.setAuthor("Test Author");
        loanedBook.setStatus(BookStatus.LOANED);
        
        // 有効な利用者
        activePatron = new Patron();
        activePatron.setId(UUID.randomUUID());
        activePatron.setName("Test Patron");
        activePatron.setContact("test@example.com");
        activePatron.setStatus(PatronStatus.ACTIVE);
        
        // 無効な利用者
        inactivePatron = new Patron();
        inactivePatron.setId(UUID.randomUUID());
        inactivePatron.setName("Inactive Patron");
        inactivePatron.setContact("inactive@example.com");
        inactivePatron.setStatus(PatronStatus.INACTIVE);
        
        // システム設定
        systemConfig = new SystemConfig();
        systemConfig.setMaxLoanLimit(5);
        systemConfig.setLoanPeriodDays(14);
    }
    
    @Test
    void testLoanBook_Success() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(activePatron.getId())).thenReturn(activePatron);
        when(configService.getConfig()).thenReturn(systemConfig);
        when(loanMapper.countByPatronIdAndStatus(activePatron.getId(), LoanStatus.ACTIVE)).thenReturn(0L);
        
        // When
        Loan result = loanService.loanBook(availableBook.getId(), activePatron.getId());
        
        // Then
        assertNotNull(result);
        assertEquals(availableBook.getId(), result.getBookId());
        assertEquals(activePatron.getId(), result.getPatronId());
        assertEquals(LocalDate.now(), result.getLoanDate());
        assertEquals(LocalDate.now().plusDays(14), result.getDueDate());
        assertEquals(LoanStatus.ACTIVE, result.getStatus());
        
        verify(loanMapper).insert(any(Loan.class));
        verify(bookMapper).update(argThat(book -> book.getStatus() == BookStatus.LOANED));
    }
    
    @Test
    void testLoanBook_BookAlreadyLoaned() {
        // Given
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> loanService.loanBook(loanedBook.getId(), activePatron.getId()));
        
        assertEquals("この蔵書は既に貸出中です", exception.getMessage());
        verify(loanMapper, never()).insert(any(Loan.class));
    }
    
    @Test
    void testLoanBook_InactivePatron() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(inactivePatron.getId())).thenReturn(inactivePatron);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> loanService.loanBook(availableBook.getId(), inactivePatron.getId()));
        
        assertEquals("無効な利用者には貸出できません", exception.getMessage());
        verify(loanMapper, never()).insert(any(Loan.class));
    }
    
    @Test
    void testLoanBook_MaxLoanLimitReached() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(activePatron.getId())).thenReturn(activePatron);
        when(configService.getConfig()).thenReturn(systemConfig);
        when(loanMapper.countByPatronIdAndStatus(activePatron.getId(), LoanStatus.ACTIVE)).thenReturn(5L);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> loanService.loanBook(availableBook.getId(), activePatron.getId()));
        
        assertEquals("最大貸出数（5冊）に達しています", exception.getMessage());
        verify(loanMapper, never()).insert(any(Loan.class));
    }
    
    @Test
    void testReturnBook_Success() {
        // Given
        Loan activeLoan = new Loan();
        activeLoan.setId(UUID.randomUUID());
        activeLoan.setBookId(loanedBook.getId());
        activeLoan.setPatronId(activePatron.getId());
        activeLoan.setLoanDate(LocalDate.now().minusDays(10));
        activeLoan.setDueDate(LocalDate.now().plusDays(4));
        activeLoan.setStatus(LoanStatus.ACTIVE);
        
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        when(loanMapper.selectByBookId(loanedBook.getId())).thenReturn(Arrays.asList(activeLoan));
        
        // When
        Loan result = loanService.returnBook(loanedBook.getId());
        
        // Then
        assertNotNull(result);
        assertEquals(LocalDate.now(), result.getReturnDate());
        assertEquals(LoanStatus.RETURNED, result.getStatus());
        assertEquals(0, result.getOverdueDays()); // 延滞なし
        
        verify(loanMapper).update(any(Loan.class));
        verify(bookMapper).update(argThat(book -> book.getStatus() == BookStatus.AVAILABLE));
    }
    
    @Test
    void testReturnBook_WithOverdue() {
        // Given
        Loan overdueLoan = new Loan();
        overdueLoan.setId(UUID.randomUUID());
        overdueLoan.setBookId(loanedBook.getId());
        overdueLoan.setPatronId(activePatron.getId());
        overdueLoan.setLoanDate(LocalDate.now().minusDays(20));
        overdueLoan.setDueDate(LocalDate.now().minusDays(5)); // 5日前が返却予定日
        overdueLoan.setStatus(LoanStatus.ACTIVE);
        
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        when(loanMapper.selectByBookId(loanedBook.getId())).thenReturn(Arrays.asList(overdueLoan));
        
        // When
        Loan result = loanService.returnBook(loanedBook.getId());
        
        // Then
        assertNotNull(result);
        assertEquals(LocalDate.now(), result.getReturnDate());
        assertEquals(LoanStatus.RETURNED, result.getStatus());
        assertEquals(5, result.getOverdueDays()); // 5日延滞
        
        verify(loanMapper).update(any(Loan.class));
        verify(bookMapper).update(argThat(book -> book.getStatus() == BookStatus.AVAILABLE));
    }
    
    @Test
    void testReturnBook_BookNotLoaned() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> loanService.returnBook(availableBook.getId()));
        
        assertEquals("この蔵書は貸出中ではありません", exception.getMessage());
        verify(loanMapper, never()).update(any(Loan.class));
    }
    
    @Test
    void testGetLoanHistoryByBook() {
        // Given
        UUID bookId = UUID.randomUUID();
        Loan loan1 = createTestLoan(bookId, LocalDate.now().minusDays(10));
        Loan loan2 = createTestLoan(bookId, LocalDate.now().minusDays(5));
        
        when(loanMapper.selectByBookId(bookId)).thenReturn(Arrays.asList(loan1, loan2));
        
        // When
        List<Loan> result = loanService.getLoanHistoryByBook(bookId);
        
        // Then
        assertEquals(2, result.size());
        // 貸出日降順でソートされていることを確認
        assertEquals(loan2.getLoanDate(), result.get(0).getLoanDate());
        assertEquals(loan1.getLoanDate(), result.get(1).getLoanDate());
    }
    
    @Test
    void testGetLoanHistoryByPatron() {
        // Given
        UUID patronId = UUID.randomUUID();
        Loan loan1 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(10));
        loan1.setPatronId(patronId);
        Loan loan2 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(5));
        loan2.setPatronId(patronId);
        
        when(loanMapper.selectByPatronIdWithDetails(patronId)).thenReturn(Arrays.asList(loan1, loan2));
        
        // When
        List<Loan> result = loanService.getLoanHistoryByPatron(patronId);
        
        // Then
        assertEquals(2, result.size());
        // 貸出日降順でソートされていることを確認
        assertEquals(loan2.getLoanDate(), result.get(0).getLoanDate());
        assertEquals(loan1.getLoanDate(), result.get(1).getLoanDate());
    }
    
    @Test
    void testGetActiveLoans() {
        // Given
        Loan activeLoan1 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(5));
        activeLoan1.setDueDate(LocalDate.now().plusDays(9)); // まだ期限内
        activeLoan1.setStatus(LoanStatus.ACTIVE);
        
        Loan activeLoan2 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(20));
        activeLoan2.setDueDate(LocalDate.now().minusDays(5)); // 延滞
        activeLoan2.setStatus(LoanStatus.ACTIVE);
        
        when(loanMapper.selectByStatusWithDetails(LoanStatus.ACTIVE))
            .thenReturn(Arrays.asList(activeLoan1, activeLoan2));
        
        // When
        List<Loan> result = loanService.getActiveLoans();
        
        // Then
        assertEquals(2, result.size());
        
        // 延滞情報が正しく設定されていることを確認
        Loan overdueResult = result.stream()
            .filter(loan -> loan.getDueDate().isBefore(LocalDate.now()))
            .findFirst().orElse(null);
        assertNotNull(overdueResult);
        assertTrue(overdueResult.getOverdueDays() > 0);
        
        Loan normalResult = result.stream()
            .filter(loan -> loan.getDueDate().isAfter(LocalDate.now()))
            .findFirst().orElse(null);
        assertNotNull(normalResult);
        assertEquals(0, normalResult.getOverdueDays());
    }
    
    @Test
    void testGetPatronLoans() {
        // Given
        UUID patronId = UUID.randomUUID();
        Loan loan1 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(10));
        loan1.setPatronId(patronId);
        loan1.setDueDate(LocalDate.now().plusDays(4));
        loan1.setStatus(LoanStatus.ACTIVE);
        
        Loan loan2 = createTestLoan(UUID.randomUUID(), LocalDate.now().minusDays(5));
        loan2.setPatronId(patronId);
        loan2.setDueDate(LocalDate.now().minusDays(1)); // 延滞
        loan2.setStatus(LoanStatus.ACTIVE);
        
        when(loanMapper.selectByPatronIdAndStatus(patronId, LoanStatus.ACTIVE))
            .thenReturn(Arrays.asList(loan1, loan2));
        
        // When
        List<Loan> result = loanService.getPatronLoans(patronId);
        
        // Then
        assertEquals(2, result.size());
        
        // 貸出日降順でソートされていることを確認
        assertEquals(loan2.getLoanDate(), result.get(0).getLoanDate());
        assertEquals(loan1.getLoanDate(), result.get(1).getLoanDate());
        
        // 延滞情報が正しく設定されていることを確認
        Loan overdueResult = result.stream()
            .filter(loan -> loan.getDueDate().isBefore(LocalDate.now()))
            .findFirst().orElse(null);
        assertNotNull(overdueResult);
        assertTrue(overdueResult.getOverdueDays() > 0);
    }
    
    @Test
    void testCalculateOverdueDays() {
        LocalDate dueDate = LocalDate.now().minusDays(5);
        
        // 延滞なし
        LocalDate onTimeReturn = LocalDate.now().minusDays(6);
        assertEquals(0, loanService.calculateOverdueDays(dueDate, onTimeReturn));
        
        // 延滞あり
        LocalDate lateReturn = LocalDate.now().minusDays(2);
        assertEquals(3, loanService.calculateOverdueDays(dueDate, lateReturn));
        
        // 現在日での計算（returnDate = null）
        assertEquals(5, loanService.calculateOverdueDays(dueDate, null));
    }
    
    @Test
    void testCanLoanBook_Success() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(activePatron.getId())).thenReturn(activePatron);
        when(configService.getConfig()).thenReturn(systemConfig);
        when(loanMapper.countByPatronIdAndStatus(activePatron.getId(), LoanStatus.ACTIVE)).thenReturn(2L);
        
        // When
        boolean result = loanService.canLoanBook(availableBook.getId(), activePatron.getId());
        
        // Then
        assertTrue(result);
    }
    
    @Test
    void testCanLoanBook_BookNotAvailable() {
        // Given
        when(bookMapper.selectById(loanedBook.getId())).thenReturn(loanedBook);
        
        // When
        boolean result = loanService.canLoanBook(loanedBook.getId(), activePatron.getId());
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testCanLoanBook_PatronInactive() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(inactivePatron.getId())).thenReturn(inactivePatron);
        
        // When
        boolean result = loanService.canLoanBook(availableBook.getId(), inactivePatron.getId());
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testCanLoanBook_MaxLimitReached() {
        // Given
        when(bookMapper.selectById(availableBook.getId())).thenReturn(availableBook);
        when(patronMapper.selectById(activePatron.getId())).thenReturn(activePatron);
        when(configService.getConfig()).thenReturn(systemConfig);
        when(loanMapper.countByPatronIdAndStatus(activePatron.getId(), LoanStatus.ACTIVE)).thenReturn(5L);
        
        // When
        boolean result = loanService.canLoanBook(availableBook.getId(), activePatron.getId());
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testGetOverdueLoansCount() {
        // Given
        when(loanMapper.countOverdueLoans(any(LocalDate.class))).thenReturn(3L);
        
        // When
        long result = loanService.getOverdueLoansCount();
        
        // Then
        assertEquals(3L, result);
        verify(loanMapper).countOverdueLoans(LocalDate.now());
    }
    
    private Loan createTestLoan(UUID bookId, LocalDate loanDate) {
        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setBookId(bookId);
        loan.setPatronId(UUID.randomUUID());
        loan.setLoanDate(loanDate);
        loan.setDueDate(loanDate.plusDays(14));
        loan.setStatus(LoanStatus.ACTIVE);
        return loan;
    }
}