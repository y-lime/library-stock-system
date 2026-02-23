package com.library.management.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

/**
 * システム設定を表すドメインモデル
 */
public class SystemConfig {
    
    /**
     * ID（固定値1）
     */
    private Long id;
    
    /**
     * 最大貸出数（1-100）
     */
    @Min(value = 1, message = "最大貸出数は1以上である必要があります")
    @Max(value = 100, message = "最大貸出数は100以下である必要があります")
    private Integer maxLoanLimit;
    
    /**
     * 貸出期間（日数、1-365）
     */
    @Min(value = 1, message = "貸出期間は1日以上である必要があります")
    @Max(value = 365, message = "貸出期間は365日以下である必要があります")
    private Integer loanPeriodDays;
    
    /**
     * 更新日時
     */
    private LocalDateTime updatedAt;
    
    /**
     * 更新者
     */
    private String updatedBy;
    
    // デフォルトコンストラクタ
    public SystemConfig() {
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getMaxLoanLimit() {
        return maxLoanLimit;
    }
    
    public void setMaxLoanLimit(Integer maxLoanLimit) {
        this.maxLoanLimit = maxLoanLimit;
    }
    
    public Integer getLoanPeriodDays() {
        return loanPeriodDays;
    }
    
    public void setLoanPeriodDays(Integer loanPeriodDays) {
        this.loanPeriodDays = loanPeriodDays;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    @Override
    public String toString() {
        return "SystemConfig{" +
                "id=" + id +
                ", maxLoanLimit=" + maxLoanLimit +
                ", loanPeriodDays=" + loanPeriodDays +
                ", updatedAt=" + updatedAt +
                ", updatedBy='" + updatedBy + '\'' +
                '}';
    }
}