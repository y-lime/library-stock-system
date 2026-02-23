package com.library.management.mapper;

import com.library.management.model.Loan;
import com.library.management.model.LoanStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * 貸出記録データアクセス用Mapperインターフェース
 */
@Mapper
public interface LoanMapper {
    
    /**
     * 貸出記録を挿入する
     * @param loan 挿入する貸出記録
     */
    void insert(Loan loan);
    
    /**
     * IDで貸出記録を検索する
     * @param id 貸出記録ID
     * @return 貸出記録、見つからない場合はnull
     */
    Loan selectById(UUID id);
    
    /**
     * 貸出記録を更新する
     * @param loan 更新する貸出記録
     */
    void update(Loan loan);
    
    /**
     * 蔵書IDで貸出記録を検索する
     * @param bookId 蔵書ID
     * @return 該当する貸出記録リスト
     */
    List<Loan> selectByBookId(UUID bookId);
    
    /**
     * 利用者IDで貸出記録を検索する
     * @param patronId 利用者ID
     * @return 該当する貸出記録リスト
     */
    List<Loan> selectByPatronId(UUID patronId);
    
    /**
     * 状態で貸出記録を検索する
     * @param status 貸出記録の状態
     * @return 該当する貸出記録リスト
     */
    List<Loan> selectByStatus(LoanStatus status);
    
    /**
     * 利用者IDと状態で貸出記録を検索する
     * @param patronId 利用者ID
     * @param status 貸出記録の状態
     * @return 該当する貸出記録リスト
     */
    List<Loan> selectByPatronIdAndStatus(@Param("patronId") UUID patronId, 
                                         @Param("status") LoanStatus status);
    
    /**
     * IDで貸出記録を検索する（蔵書・利用者情報を含む）
     * @param id 貸出記録ID
     * @return 貸出記録（蔵書・利用者情報を含む）、見つからない場合はnull
     */
    Loan selectByIdWithDetails(UUID id);
    
    /**
     * 状態で貸出記録を検索する（蔵書・利用者情報を含む）
     * @param status 貸出記録の状態
     * @return 該当する貸出記録リスト（蔵書・利用者情報を含む）
     */
    List<Loan> selectByStatusWithDetails(LoanStatus status);
    
    /**
     * 利用者IDで貸出記録を検索する（蔵書・利用者情報を含む）
     * @param patronId 利用者ID
     * @return 該当する貸出記録リスト（蔵書・利用者情報を含む）
     */
    List<Loan> selectByPatronIdWithDetails(UUID patronId);
    
    /**
     * 利用者IDと状態で貸出記録数を取得する
     * @param patronId 利用者ID
     * @param status 貸出記録の状態
     * @return 該当する貸出記録数
     */
    long countByPatronIdAndStatus(@Param("patronId") UUID patronId, 
                                  @Param("status") LoanStatus status);
    
    /**
     * 状態で貸出記録数を取得する
     * @param status 貸出記録の状態
     * @return 該当する貸出記録数
     */
    long countByStatus(LoanStatus status);
    
    /**
     * 延滞している貸出記録を検索する
     * @param date 基準日（通常は現在日）
     * @return 延滞している貸出記録リスト（蔵書・利用者情報を含む）
     */
    List<Loan> selectOverdueLoans(LocalDate date);
    
    /**
     * 延滞している貸出記録数を取得する
     * @param date 基準日（通常は現在日）
     * @return 延滞している貸出記録数
     */
    long countOverdueLoans(LocalDate date);
    
    /**
     * 期間内の貸出記録を検索する
     * @param startDate 開始日
     * @param endDate 終了日
     * @return 該当する貸出記録リスト
     */
    List<Loan> selectLoansByDateRange(@Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate);
    
    /**
     * 期間内の返却記録を検索する
     * @param startDate 開始日
     * @param endDate 終了日
     * @return 該当する返却記録リスト
     */
    List<Loan> selectReturnsByDateRange(@Param("startDate") LocalDate startDate, 
                                        @Param("endDate") LocalDate endDate);
}