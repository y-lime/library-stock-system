package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * 貸出管理のビジネスロジックを担当するサービス
 * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 4.1, 4.2, 4.3, 4.4, 4.5, 
 *              7.1, 7.2, 7.3, 7.4, 8.1, 8.2, 8.3, 8.4, 12.4, 13.1, 13.2, 13.3, 13.4
 */
@Service
@Transactional
public class LoanService {
    
    private final LoanMapper loanMapper;
    private final BookMapper bookMapper;
    private final PatronMapper patronMapper;
    private final ConfigService configService;
    
    @Autowired
    public LoanService(LoanMapper loanMapper, BookMapper bookMapper, 
                      PatronMapper patronMapper, ConfigService configService) {
        this.loanMapper = loanMapper;
        this.bookMapper = bookMapper;
        this.patronMapper = patronMapper;
        this.configService = configService;
    }
    
    /**
     * 蔵書を貸出する
     * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 12.4
     * 
     * @param bookId 蔵書ID
     * @param patronId 利用者ID
     * @return 作成された貸出記録
     * @throws IllegalArgumentException 貸出できない場合
     */
    public Loan loanBook(UUID bookId, UUID patronId) {
        if (bookId == null) {
            throw new IllegalArgumentException("蔵書IDは必須です");
        }
        if (patronId == null) {
            throw new IllegalArgumentException("利用者IDは必須です");
        }
        
        // 蔵書の存在確認と状態チェック
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("指定された蔵書が見つかりません");
        }
        
        // 既に貸出中の蔵書は貸出できない (Requirements 3.2)
        if (book.getStatus() == BookStatus.LOANED) {
            throw new IllegalArgumentException("この蔵書は既に貸出中です");
        }
        
        // 利用可能でない蔵書は貸出できない
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalArgumentException("この蔵書は貸出できません");
        }
        
        // 利用者の存在確認と状態チェック
        Patron patron = patronMapper.selectById(patronId);
        if (patron == null) {
            throw new IllegalArgumentException("指定された利用者が見つかりません");
        }
        
        // 無効な利用者は貸出できない (Requirements 12.4)
        if (patron.getStatus() == PatronStatus.INACTIVE) {
            throw new IllegalArgumentException("無効な利用者には貸出できません");
        }
        
        // 最大貸出数制限チェック (Requirements 3.6)
        SystemConfig config = configService.getConfig();
        long currentLoansCount = loanMapper.countByPatronIdAndStatus(patronId, LoanStatus.ACTIVE);
        if (currentLoansCount >= config.getMaxLoanLimit()) {
            throw new IllegalArgumentException("最大貸出数（" + config.getMaxLoanLimit() + "冊）に達しています");
        }
        
        // 貸出記録を作成
        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setBookId(bookId);
        loan.setPatronId(patronId);
        loan.setLoanDate(LocalDate.now());
        
        // 返却予定日を自動計算 (Requirements 3.4)
        loan.setDueDate(loan.getLoanDate().plusDays(config.getLoanPeriodDays()));
        
        loan.setStatus(LoanStatus.ACTIVE);
        
        // 貸出記録を保存
        loanMapper.insert(loan);
        
        // 蔵書の状態を「貸出中」に変更 (Requirements 3.1)
        book.setStatus(BookStatus.LOANED);
        bookMapper.update(book);
        
        return loan;
    }
    
    /**
     * 蔵書を返却する
     * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
     * 
     * @param bookId 蔵書ID
     * @return 更新された貸出記録
     * @throws IllegalArgumentException 返却できない場合
     */
    public Loan returnBook(UUID bookId) {
        if (bookId == null) {
            throw new IllegalArgumentException("蔵書IDは必須です");
        }
        
        // 蔵書の存在確認
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("指定された蔵書が見つかりません");
        }
        
        // 貸出中でない蔵書は返却できない (Requirements 4.2)
        if (book.getStatus() != BookStatus.LOANED) {
            throw new IllegalArgumentException("この蔵書は貸出中ではありません");
        }
        
        // アクティブな貸出記録を検索
        List<Loan> activeLoans = loanMapper.selectByBookId(bookId);
        Loan activeLoan = null;
        for (Loan loan : activeLoans) {
            if (loan.getStatus() == LoanStatus.ACTIVE) {
                activeLoan = loan;
                break;
            }
        }
        
        if (activeLoan == null) {
            throw new IllegalArgumentException("この蔵書のアクティブな貸出記録が見つかりません");
        }
        
        // 返却処理
        LocalDate returnDate = LocalDate.now();
        activeLoan.setReturnDate(returnDate);
        activeLoan.setStatus(LoanStatus.RETURNED);
        
        // 延滞日数を計算 (Requirements 4.4)
        if (returnDate.isAfter(activeLoan.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(activeLoan.getDueDate(), returnDate);
            activeLoan.setOverdueDays((int) overdueDays);
        } else {
            activeLoan.setOverdueDays(0);
        }
        
        // 貸出記録を更新
        loanMapper.update(activeLoan);
        
        // 蔵書の状態を「利用可能」に変更 (Requirements 4.1)
        book.setStatus(BookStatus.AVAILABLE);
        bookMapper.update(book);
        
        return activeLoan;
    }
    
    /**
     * 貸出履歴を取得する（全体）
     * Requirements: 7.4
     * 
     * @return 貸出履歴リスト（貸出日降順）
     */
    @Transactional(readOnly = true)
    public List<Loan> getLoanHistory() {
        // 全ての貸出記録を取得（詳細情報付き）
        List<Loan> activeLoans = loanMapper.selectByStatusWithDetails(LoanStatus.ACTIVE);
        List<Loan> returnedLoans = loanMapper.selectByStatusWithDetails(LoanStatus.RETURNED);
        
        // 結合してソート（貸出日降順）
        activeLoans.addAll(returnedLoans);
        activeLoans.sort((a, b) -> b.getLoanDate().compareTo(a.getLoanDate()));
        
        return activeLoans;
    }
    
    /**
     * 蔵書別貸出履歴を取得する
     * Requirements: 7.1, 7.3, 7.4
     * 
     * @param bookId 蔵書ID
     * @return 該当蔵書の貸出履歴リスト（貸出日降順）
     */
    @Transactional(readOnly = true)
    public List<Loan> getLoanHistoryByBook(UUID bookId) {
        if (bookId == null) {
            throw new IllegalArgumentException("蔵書IDは必須です");
        }
        
        List<Loan> loans = loanMapper.selectByBookId(bookId);
        
        // 貸出日降順でソート (Requirements 7.4)
        loans.sort((a, b) -> b.getLoanDate().compareTo(a.getLoanDate()));
        
        return loans;
    }
    
    /**
     * 利用者別貸出履歴を取得する
     * Requirements: 7.2, 7.3, 7.4
     * 
     * @param patronId 利用者ID
     * @return 該当利用者の貸出履歴リスト（貸出日降順）
     */
    @Transactional(readOnly = true)
    public List<Loan> getLoanHistoryByPatron(UUID patronId) {
        if (patronId == null) {
            throw new IllegalArgumentException("利用者IDは必須です");
        }
        
        List<Loan> loans = loanMapper.selectByPatronIdWithDetails(patronId);
        
        // 貸出日降順でソート (Requirements 7.4)
        loans.sort((a, b) -> b.getLoanDate().compareTo(a.getLoanDate()));
        
        return loans;
    }
    
    /**
     * 貸出中一覧を取得する
     * Requirements: 8.1, 8.2, 8.3, 8.4
     * 
     * @return 貸出中の貸出記録リスト（返却予定日昇順）
     */
    @Transactional(readOnly = true)
    public List<Loan> getActiveLoans() {
        List<Loan> activeLoans = loanMapper.selectByStatusWithDetails(LoanStatus.ACTIVE);
        
        // 各貸出記録に経過日数と延滞情報を設定
        LocalDate today = LocalDate.now();
        for (Loan loan : activeLoans) {
            // 経過日数を計算
            long daysSinceLoan = ChronoUnit.DAYS.between(loan.getLoanDate(), today);
            
            // 延滞判定 (Requirements 8.3)
            if (today.isAfter(loan.getDueDate())) {
                long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
                loan.setOverdueDays((int) overdueDays);
            } else {
                loan.setOverdueDays(0);
            }
        }
        
        // 返却予定日昇順でソート (Requirements 8.4)
        activeLoans.sort((a, b) -> a.getDueDate().compareTo(b.getDueDate()));
        
        return activeLoans;
    }
    
    /**
     * 利用者の貸出状況を取得する
     * Requirements: 13.1, 13.2, 13.3, 13.4
     * 
     * @param patronId 利用者ID
     * @return 該当利用者の現在の貸出記録リスト（貸出日降順）
     */
    @Transactional(readOnly = true)
    public List<Loan> getPatronLoans(UUID patronId) {
        if (patronId == null) {
            throw new IllegalArgumentException("利用者IDは必須です");
        }
        
        List<Loan> patronLoans = loanMapper.selectByPatronIdAndStatus(patronId, LoanStatus.ACTIVE);
        
        // 各貸出記録に経過日数と延滞情報を設定
        LocalDate today = LocalDate.now();
        for (Loan loan : patronLoans) {
            // 経過日数を計算
            long daysSinceLoan = ChronoUnit.DAYS.between(loan.getLoanDate(), today);
            
            // 延滞判定 (Requirements 13.3)
            if (today.isAfter(loan.getDueDate())) {
                long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
                loan.setOverdueDays((int) overdueDays);
            } else {
                loan.setOverdueDays(0);
            }
        }
        
        // 貸出日降順でソート (Requirements 13.4)
        patronLoans.sort((a, b) -> b.getLoanDate().compareTo(a.getLoanDate()));
        
        return patronLoans;
    }
    
    /**
     * 延滞日数を計算する
     * Requirements: 4.4, 8.3, 13.3
     * 
     * @param dueDate 返却予定日
     * @param returnDate 実際の返却日（nullの場合は現在日を使用）
     * @return 延滞日数（延滞していない場合は0）
     */
    public int calculateOverdueDays(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null) {
            return 0;
        }
        
        LocalDate compareDate = returnDate != null ? returnDate : LocalDate.now();
        
        if (compareDate.isAfter(dueDate)) {
            return (int) ChronoUnit.DAYS.between(dueDate, compareDate);
        }
        
        return 0;
    }
    
    /**
     * 貸出可能性をチェックする
     * Requirements: 3.2, 3.6, 12.4
     * 
     * @param bookId 蔵書ID
     * @param patronId 利用者ID
     * @return 貸出可能な場合はtrue
     */
    @Transactional(readOnly = true)
    public boolean canLoanBook(UUID bookId, UUID patronId) {
        try {
            // 蔵書の状態チェック
            Book book = bookMapper.selectById(bookId);
            if (book == null || book.getStatus() != BookStatus.AVAILABLE) {
                return false;
            }
            
            // 利用者の状態チェック
            Patron patron = patronMapper.selectById(patronId);
            if (patron == null || patron.getStatus() != PatronStatus.ACTIVE) {
                return false;
            }
            
            // 最大貸出数チェック
            SystemConfig config = configService.getConfig();
            long currentLoansCount = loanMapper.countByPatronIdAndStatus(patronId, LoanStatus.ACTIVE);
            if (currentLoansCount >= config.getMaxLoanLimit()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 延滞中の貸出記録を取得する
     * Requirements: 8.3, 13.3
     * 
     * @return 延滞中の貸出記録リスト
     */
    @Transactional(readOnly = true)
    public List<Loan> getOverdueLoans() {
        return loanMapper.selectOverdueLoans(LocalDate.now());
    }
    
    /**
     * 延滞中の貸出記録数を取得する
     * Requirements: 8.3
     * 
     * @return 延滞中の貸出記録数
     */
    @Transactional(readOnly = true)
    public long getOverdueLoansCount() {
        return loanMapper.countOverdueLoans(LocalDate.now());
    }
}