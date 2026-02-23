package com.library.management.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * 貸出記録を表すドメインモデル
 */
public class Loan {
    
    /**
     * 一意の貸出ID
     */
    private UUID id;
    
    /**
     * 蔵書ID
     */
    private UUID bookId;
    
    /**
     * 利用者ID
     */
    private UUID patronId;
    
    /**
     * 貸出日
     */
    private LocalDate loanDate;
    
    /**
     * 返却予定日
     */
    private LocalDate dueDate;
    
    /**
     * 実際の返却日
     */
    private LocalDate returnDate;
    
    /**
     * 延滞日数
     */
    private Integer overdueDays;
    
    /**
     * 状態
     */
    private LoanStatus status;
    
    /**
     * 結合用蔵書情報（オプション）
     */
    private Book book;
    
    /**
     * 結合用利用者情報（オプション）
     */
    private Patron patron;
    
    // デフォルトコンストラクタ
    public Loan() {
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getBookId() {
        return bookId;
    }
    
    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }
    
    public UUID getPatronId() {
        return patronId;
    }
    
    public void setPatronId(UUID patronId) {
        this.patronId = patronId;
    }
    
    public LocalDate getLoanDate() {
        return loanDate;
    }
    
    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public Integer getOverdueDays() {
        return overdueDays;
    }
    
    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }
    
    public LoanStatus getStatus() {
        return status;
    }
    
    public void setStatus(LoanStatus status) {
        this.status = status;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public Patron getPatron() {
        return patron;
    }
    
    public void setPatron(Patron patron) {
        this.patron = patron;
    }
    
    @Override
    public String toString() {
        return "Loan{" +
                "id=" + id +
                ", bookId=" + bookId +
                ", patronId=" + patronId +
                ", loanDate=" + loanDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", overdueDays=" + overdueDays +
                ", status=" + status +
                ", book=" + book +
                ", patron=" + patron +
                '}';
    }
}