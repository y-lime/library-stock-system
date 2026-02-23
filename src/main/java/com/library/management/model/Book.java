package com.library.management.model;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 蔵書を表すドメインモデル
 */
public class Book {
    
    /**
     * 一意の蔵書ID
     */
    private UUID id;
    
    /**
     * ISBN（オプション）
     */
    private String isbn;
    
    /**
     * タイトル（必須）
     */
    @NotBlank(message = "タイトルは必須です")
    private String title;
    
    /**
     * 著者（必須）
     */
    @NotBlank(message = "著者は必須です")
    private String author;
    
    /**
     * 出版社
     */
    private String publisher;
    
    /**
     * 出版年
     */
    private Integer publishYear;
    
    /**
     * 状態
     */
    private BookStatus status;
    
    /**
     * 登録日時
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新日時
     */
    private LocalDateTime updatedAt;
    
    /**
     * 除籍日時
     */
    private LocalDateTime decommissionedAt;
    
    /**
     * 除籍理由
     */
    private String decommissionReason;
    
    // デフォルトコンストラクタ
    public Book() {
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getPublisher() {
        return publisher;
    }
    
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public Integer getPublishYear() {
        return publishYear;
    }
    
    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }
    
    public BookStatus getStatus() {
        return status;
    }
    
    public void setStatus(BookStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getDecommissionedAt() {
        return decommissionedAt;
    }
    
    public void setDecommissionedAt(LocalDateTime decommissionedAt) {
        this.decommissionedAt = decommissionedAt;
    }
    
    public String getDecommissionReason() {
        return decommissionReason;
    }
    
    public void setDecommissionReason(String decommissionReason) {
        this.decommissionReason = decommissionReason;
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", publisher='" + publisher + '\'' +
                ", publishYear=" + publishYear +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", decommissionedAt=" + decommissionedAt +
                ", decommissionReason='" + decommissionReason + '\'' +
                '}';
    }
}