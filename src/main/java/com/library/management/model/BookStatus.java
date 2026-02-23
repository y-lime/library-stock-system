package com.library.management.model;

/**
 * 蔵書の状態を表すEnum
 */
public enum BookStatus {
    /**
     * 利用可能
     */
    AVAILABLE,
    
    /**
     * 貸出中
     */
    LOANED,
    
    /**
     * 除籍
     */
    DECOMMISSIONED
}