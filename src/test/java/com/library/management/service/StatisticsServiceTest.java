package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.BookStatus;
import com.library.management.model.LoanStatus;
import com.library.management.model.PatronStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * StatisticsServiceのユニットテスト
 */
@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private PatronMapper patronMapper;

    @Mock
    private LoanMapper loanMapper;

    @InjectMocks
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {
        // テスト前の初期化処理
    }

    @Test
    void testGetBookStatistics() {
        // Given
        when(bookMapper.countByStatus(BookStatus.AVAILABLE)).thenReturn(10L);
        when(bookMapper.countByStatus(BookStatus.LOANED)).thenReturn(5L);
        when(bookMapper.countByStatus(BookStatus.DECOMMISSIONED)).thenReturn(2L);

        // When
        Map<String, Long> result = statisticsService.getBookStatistics();

        // Then
        assertNotNull(result);
        assertEquals(17L, result.get("totalCount"));
        assertEquals(10L, result.get("availableCount"));
        assertEquals(5L, result.get("loanedCount"));
        assertEquals(2L, result.get("decommissionedCount"));

        verify(bookMapper).countByStatus(BookStatus.AVAILABLE);
        verify(bookMapper).countByStatus(BookStatus.LOANED);
        verify(bookMapper).countByStatus(BookStatus.DECOMMISSIONED);
    }

    @Test
    void testGetBookStatistics_WithException() {
        // Given
        when(bookMapper.countByStatus(any())).thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Long> result = statisticsService.getBookStatistics();

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("totalCount"));
        assertEquals(0L, result.get("availableCount"));
        assertEquals(0L, result.get("loanedCount"));
        assertEquals(0L, result.get("decommissionedCount"));
    }

    @Test
    void testGetPatronStatistics() {
        // Given
        when(patronMapper.countByStatus(PatronStatus.ACTIVE)).thenReturn(25L);
        when(patronMapper.countByStatus(PatronStatus.INACTIVE)).thenReturn(3L);

        // When
        Map<String, Long> result = statisticsService.getPatronStatistics();

        // Then
        assertNotNull(result);
        assertEquals(28L, result.get("totalCount"));
        assertEquals(25L, result.get("activeCount"));
        assertEquals(3L, result.get("inactiveCount"));

        verify(patronMapper).countByStatus(PatronStatus.ACTIVE);
        verify(patronMapper).countByStatus(PatronStatus.INACTIVE);
    }

    @Test
    void testGetPatronStatistics_WithException() {
        // Given
        when(patronMapper.countByStatus(any())).thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Long> result = statisticsService.getPatronStatistics();

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("totalCount"));
        assertEquals(0L, result.get("activeCount"));
        assertEquals(0L, result.get("inactiveCount"));
    }

    @Test
    void testGetLoanStatistics() {
        // Given
        when(loanMapper.countByStatus(LoanStatus.ACTIVE)).thenReturn(8L);
        when(loanMapper.countByStatus(LoanStatus.RETURNED)).thenReturn(15L);

        // When
        Map<String, Long> result = statisticsService.getLoanStatistics();

        // Then
        assertNotNull(result);
        assertEquals(23L, result.get("totalLoansCount"));
        assertEquals(8L, result.get("activeLoansCount"));
        assertEquals(15L, result.get("returnedLoansCount"));

        verify(loanMapper).countByStatus(LoanStatus.ACTIVE);
        verify(loanMapper).countByStatus(LoanStatus.RETURNED);
    }

    @Test
    void testGetLoanStatistics_WithException() {
        // Given
        when(loanMapper.countByStatus(any())).thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Long> result = statisticsService.getLoanStatistics();

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("totalLoansCount"));
        assertEquals(0L, result.get("activeLoansCount"));
        assertEquals(0L, result.get("returnedLoansCount"));
    }

    @Test
    void testGetOverdueStatistics() {
        // Given
        when(loanMapper.countOverdueLoans(any(LocalDate.class))).thenReturn(3L);

        // When
        Map<String, Long> result = statisticsService.getOverdueStatistics();

        // Then
        assertNotNull(result);
        assertEquals(3L, result.get("overdueCount"));

        verify(loanMapper).countOverdueLoans(any(LocalDate.class));
    }

    @Test
    void testGetOverdueStatistics_WithException() {
        // Given
        when(loanMapper.countOverdueLoans(any(LocalDate.class))).thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Long> result = statisticsService.getOverdueStatistics();

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("overdueCount"));
    }

    @Test
    void testGetStatisticsByDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        
        when(loanMapper.selectLoansByDateRange(startDate, endDate)).thenReturn(new ArrayList<>() {{
            // 5件の貸出記録をシミュレート
            for (int i = 0; i < 5; i++) {
                add(null); // 実際のLoanオブジェクトは不要、サイズのみ重要
            }
        }});
        
        when(loanMapper.selectReturnsByDateRange(startDate, endDate)).thenReturn(new ArrayList<>() {{
            // 3件の返却記録をシミュレート
            for (int i = 0; i < 3; i++) {
                add(null); // 実際のLoanオブジェクトは不要、サイズのみ重要
            }
        }});

        // When
        Map<String, Long> result = statisticsService.getStatisticsByDateRange(startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(5L, result.get("loansInPeriod"));
        assertEquals(3L, result.get("returnsInPeriod"));
        assertEquals(startDate.toEpochDay(), result.get("startDate"));
        assertEquals(endDate.toEpochDay(), result.get("endDate"));

        verify(loanMapper).selectLoansByDateRange(startDate, endDate);
        verify(loanMapper).selectReturnsByDateRange(startDate, endDate);
    }

    @Test
    void testGetStatisticsByDateRange_InvalidParameters() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 31);
        LocalDate endDate = LocalDate.of(2024, 1, 1); // 開始日が終了日より後

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getStatisticsByDateRange(startDate, endDate);
        });
    }

    @Test
    void testGetStatisticsByDateRange_NullParameters() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getStatisticsByDateRange(null, LocalDate.now());
        });

        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getStatisticsByDateRange(LocalDate.now(), null);
        });
    }

    @Test
    void testGetStatisticsByDateRange_WithException() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        
        when(loanMapper.selectLoansByDateRange(any(), any())).thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Long> result = statisticsService.getStatisticsByDateRange(startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("loansInPeriod"));
        assertEquals(0L, result.get("returnsInPeriod"));
        assertEquals(startDate.toEpochDay(), result.get("startDate"));
        assertEquals(endDate.toEpochDay(), result.get("endDate"));
    }

    @Test
    void testGetAllStatistics() {
        // Given
        when(bookMapper.countByStatus(BookStatus.AVAILABLE)).thenReturn(10L);
        when(bookMapper.countByStatus(BookStatus.LOANED)).thenReturn(5L);
        when(bookMapper.countByStatus(BookStatus.DECOMMISSIONED)).thenReturn(2L);
        when(patronMapper.countByStatus(PatronStatus.ACTIVE)).thenReturn(25L);
        when(patronMapper.countByStatus(PatronStatus.INACTIVE)).thenReturn(3L);
        when(loanMapper.countByStatus(LoanStatus.ACTIVE)).thenReturn(8L);
        when(loanMapper.countByStatus(LoanStatus.RETURNED)).thenReturn(15L);
        when(loanMapper.countOverdueLoans(any(LocalDate.class))).thenReturn(3L);

        // When
        Map<String, Object> result = statisticsService.getAllStatistics();

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("bookStatistics"));
        assertTrue(result.containsKey("patronStatistics"));
        assertTrue(result.containsKey("loanStatistics"));
        assertTrue(result.containsKey("overdueStatistics"));
        assertTrue(result.containsKey("generatedAt"));

        @SuppressWarnings("unchecked")
        Map<String, Long> bookStats = (Map<String, Long>) result.get("bookStatistics");
        assertEquals(17L, bookStats.get("totalCount"));
    }

    @Test
    void testGetMonthlyStatistics() {
        // Given
        int year = 2024;
        int month = 1;
        LocalDate expectedStartDate = LocalDate.of(2024, 1, 1);
        LocalDate expectedEndDate = LocalDate.of(2024, 1, 31);
        
        when(loanMapper.selectLoansByDateRange(expectedStartDate, expectedEndDate)).thenReturn(new ArrayList<>());
        when(loanMapper.selectReturnsByDateRange(expectedStartDate, expectedEndDate)).thenReturn(new ArrayList<>());

        // When
        Map<String, Long> result = statisticsService.getMonthlyStatistics(year, month);

        // Then
        assertNotNull(result);
        verify(loanMapper).selectLoansByDateRange(expectedStartDate, expectedEndDate);
        verify(loanMapper).selectReturnsByDateRange(expectedStartDate, expectedEndDate);
    }

    @Test
    void testGetMonthlyStatistics_InvalidYear() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getMonthlyStatistics(1800, 1);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getMonthlyStatistics(2200, 1);
        });
    }

    @Test
    void testGetMonthlyStatistics_InvalidMonth() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getMonthlyStatistics(2024, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getMonthlyStatistics(2024, 13);
        });
    }

    @Test
    void testGetYearlyStatistics() {
        // Given
        int year = 2024;
        LocalDate expectedStartDate = LocalDate.of(2024, 1, 1);
        LocalDate expectedEndDate = LocalDate.of(2024, 12, 31);
        
        when(loanMapper.selectLoansByDateRange(expectedStartDate, expectedEndDate)).thenReturn(new ArrayList<>());
        when(loanMapper.selectReturnsByDateRange(expectedStartDate, expectedEndDate)).thenReturn(new ArrayList<>());

        // When
        Map<String, Long> result = statisticsService.getYearlyStatistics(year);

        // Then
        assertNotNull(result);
        verify(loanMapper).selectLoansByDateRange(expectedStartDate, expectedEndDate);
        verify(loanMapper).selectReturnsByDateRange(expectedStartDate, expectedEndDate);
    }

    @Test
    void testGetYearlyStatistics_InvalidYear() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getYearlyStatistics(1800);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            statisticsService.getYearlyStatistics(2200);
        });
    }
}