package com.library.management.model;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 利用者を表すドメインモデル
 */
public class Patron {
    
    /**
     * 一意の利用者ID
     */
    private UUID id;
    
    /**
     * 氏名（必須）
     */
    @NotBlank(message = "氏名は必須です")
    private String name;
    
    /**
     * 連絡先（必須、一意）
     */
    @NotBlank(message = "連絡先は必須です")
    private String contact;
    
    /**
     * 住所
     */
    private String address;
    
    /**
     * 状態
     */
    private PatronStatus status;
    
    /**
     * 登録日時
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新日時
     */
    private LocalDateTime updatedAt;
    
    /**
     * 無効化日時
     */
    private LocalDateTime deactivatedAt;
    
    /**
     * 無効化理由
     */
    private String deactivationReason;
    
    // デフォルトコンストラクタ
    public Patron() {
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getContact() {
        return contact;
    }
    
    public void setContact(String contact) {
        this.contact = contact;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public PatronStatus getStatus() {
        return status;
    }
    
    public void setStatus(PatronStatus status) {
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
    
    public LocalDateTime getDeactivatedAt() {
        return deactivatedAt;
    }
    
    public void setDeactivatedAt(LocalDateTime deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }
    
    public String getDeactivationReason() {
        return deactivationReason;
    }
    
    public void setDeactivationReason(String deactivationReason) {
        this.deactivationReason = deactivationReason;
    }
    
    @Override
    public String toString() {
        return "Patron{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", contact='" + contact + '\'' +
                ", address='" + address + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", deactivatedAt=" + deactivatedAt +
                ", deactivationReason='" + deactivationReason + '\'' +
                '}';
    }
}