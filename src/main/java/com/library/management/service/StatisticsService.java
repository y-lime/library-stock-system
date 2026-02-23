package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.BookStatus;
import com.library.management.model.LoanStatus;
import com.library.management.model.PatronStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 統計情報の提供を担当するサービス
 * Requirements: 14.1, 14.2, 14.3, 14.4
 */
@Service
@Transactional(readOnly = true)
public class StatisticsService {
    
    private final BookMapper bookMapper;
    private final PatronMapper patronMapper;
    private final LoanMapper loanMapper;
    
    @Autowired
    public StatisticsService(BookMapper bookMapper, PatronMapper patronMapper, LoanMapper loanMapper) {
        this.bookMapper = bookMapper;
        this.patronMapper = patronMapper;
        this.loanMapper = loanMapper;
    }
    
    /**
     * 蔵書統計を取得する
     * Requirements: 14.1
     * 
     * @return 蔵書統計情報（総蔵書数、利用可能数、貸出中数、除籍数）
     */
    public Map<String, Long> getBookStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        
        try {
            // 各状態別の蔵書数を取得
            long availableCount = bookMapper.countByStatus(BookStatus.AVAILABLE);
            long loanedCount = bookMapper.countByStatus(BookStatus.LOANED);
            long decommissionedCount = bookMapper.countByStatus(BookStatus.DECOMMISSIONED);
            
            // 総蔵書数を計算
            long totalCount = availableCount + loanedCount + decommissionedCount;
            
            statistics.put("totalCount", totalCount);
            statistics.put("availableCount", availableCount);
            statistics.put("loanedCount", loanedCount);
            statistics.put("decommissionedCount", decommissionedCount);
            
        } catch (Exception e) {
            // エラーが発生した場合は0で初期化
            statistics.put("totalCount", 0L);
            statistics.put("availableCount", 0L);
            statistics.put("loanedCount", 0L);
            statistics.put("decommissionedount", 0L);
        }
        
        return statistics;
    }
    
    /**
     * 利用者統計を取得する
     * Requirements: 14.4
     * 
     * @return 利用者統計情報（総利用者数、有効利用者数、無効利用者数）
     */
    public Map<String, Long> getPatronStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        
        try {
            // 各状態別の利用者数を取得
            long activeCount = patronMapper.countByStatus(PatronStatus.ACTIVE);
            long inactiveCount = patronMapper.countByStatus(PatronStatus.INACTIVE);
            
            // 総利用者数を計算
            long totalCount = activeCount + inactiveCount;
            
            statistics.put("total_count", totalCount);
            statistics.put("active_count", activeCount);
            statistics.put("inactive_count", inactiveCount);
            
        } catch (Exception e) {
            // エラーが発生した場合は0で初期化
            statistics.put("total_count", 0L);
            statistics.put("active_count", 0L);
            statistics.put("inactive_count", 0L);
        }
        
        return statistics;
    }
    
    /**
     * 貸出統計を取得する
     * Requirements: 14.3
     * 
     * @return 貸出統計情報（現在貸出中数、総貸出記録数、返却済み数）
     */
    public Map<String, Long> getLoanStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        
        try {
            // アクティブな貸出記録数を取得（現在貸出中）
            long activeLoansCount = loanMapper.countByStatus(LoanStatus.ACTIVE);
            
            // 返却済み貸出記録数を取得
            long returnedLoansCount = loanMapper.countByStatus(LoanStatus.RETURNED);
            
            // 総貸出記録数を計算
            long totalLoansCount = activeLoansCount + returnedLoansCount;
            
            statistics.put("totalLoansCount", totalLoansCount);
            statistics.put("activeLoansCount", activeLoansCount);
            statistics.put("returnedLoansCount", returnedLoansCount);
            
        } catch (Exception e) {
            // エラーが発生した場合は0で初期化
            statistics.put("totalLoansCount", 0L);
            statistics.put("activeLoansCount", 0L);
            statistics.put("returnedLoansCount", 0L);
        }
        
        return statistics;
    }
    
    /**
     * 延滞統計を取得する
     * Requirements: 14.2
     * 
     * @return 延滞統計情報（現在の延滞数）
     */
    public Map<String, Long> getOverdueStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        
        try {
            // 現在の延滞数を取得
            long overdueCount = loanMapper.countOverdueLoans(LocalDate.now());
            
            statistics.put("overdueCount", overdueCount);
            
        } catch (Exception e) {
            // エラーが発生した場合は0で初期化
            statistics.put("overdueCount", 0L);
        }
        
        return statistics;
    }
    
    /**
     * 期間別統計を取得する
     * Requirements: 14.3
     * 
     * @param startDate 開始日
     * @param endDate 終了日
     * @return 期間別統計情報（期間内の貸出件数と返却件数）
     */
    public Map<String, Long> getStatisticsByDateRange(LocalDate startDate, LocalDate endDate) {
        Map<String, Long> statistics = new HashMap<>();
        
        // パラメータバリデーション
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("開始日と終了日は必須です");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("開始日は終了日より前である必要があります");
        }
        
        try {
            // 期間内の貸出件数を取得
            long loansInPeriod = loanMapper.selectLoansByDateRange(startDate, endDate).size();
            
            // 期間内の返却件数を取得
            long returnsInPeriod = loanMapper.selectReturnsByDateRange(startDate, endDate).size();
            
            statistics.put("loansInPeriod", loansInPeriod);
            statistics.put("returnsInPeriod", returnsInPeriod);
            statistics.put("startDate", startDate.toEpochDay()); // 日付を数値として保存
            statistics.put("endDate", endDate.toEpochDay());     // 日付を数値として保存
            
        } catch (Exception e) {
            // エラーが発生した場合は0で初期化
            statistics.put("loansInPeriod", 0L);
            statistics.put("returnsInPeriod", 0L);
            statistics.put("startDate", startDate.toEpochDay());
            statistics.put("endDate", endDate.toEpochDay());
        }
        
        return statistics;
    }
    
    /**
     * 全体統計を取得する（ダッシュボード用）
     * Requirements: 14.1, 14.2, 14.3, 14.4
     * 
     * @return 全体統計情報
     */
    public Map<String, Object> getAllStatistics() {
        Map<String, Object> allStatistics = new HashMap<>();
        
        try {
            // 各種統計を取得
            allStatistics.put("bookStatistics", getBookStatistics());
            allStatistics.put("patronStatistics", getPatronStatistics());
            allStatistics.put("loanStatistics", getLoanStatistics());
            allStatistics.put("overdueStatistics", getOverdueStatistics());
            
            // 統計取得日時を記録
            allStatistics.put("generatedAt", LocalDate.now().toString());
            
        } catch (Exception e) {
            // エラーが発生した場合は空の統計を返す
            allStatistics.put("bookStatistics", new HashMap<String, Long>());
            allStatistics.put("patronStatistics", new HashMap<String, Long>());
            allStatistics.put("loanStatistics", new HashMap<String, Long>());
            allStatistics.put("overdueStatistics", new HashMap<String, Long>());
            allStatistics.put("generatedAt", LocalDate.now().toString());
            allStatistics.put("error", "統計の取得中にエラーが発生しました");
        }
        
        return allStatistics;
    }
    
    /**
     * 月別統計を取得する（指定した月の統計）
     * Requirements: 14.3
     * 
     * @param year 年
     * @param month 月（1-12）
     * @return 月別統計情報
     */
    public Map<String, Long> getMonthlyStatistics(int year, int month) {
        // パラメータバリデーション
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException("年は1900-2100の範囲で指定してください");
        }
        
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("月は1-12の範囲で指定してください");
        }
        
        // 月の開始日と終了日を計算
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        return getStatisticsByDateRange(startDate, endDate);
    }
    
    /**
     * 年別統計を取得する（指定した年の統計）
     * Requirements: 14.3
     * 
     * @param year 年
     * @return 年別統計情報
     */
    public Map<String, Long> getYearlyStatistics(int year) {
        // パラメータバリデーション
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException("年は1900-2100の範囲で指定してください");
        }
        
        // 年の開始日と終了日を計算
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        
        return getStatisticsByDateRange(startDate, endDate);
    }
}