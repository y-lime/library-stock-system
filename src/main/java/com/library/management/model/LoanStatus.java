package com.library.management.model;

/**
 * 貸出記録の状態を表すEnum
 */
public enum LoanStatus {
    /**
     * 貸出中
     */
    ACTIVE,
    
    /**
     * 返却済み
     */
    RETURNED
}