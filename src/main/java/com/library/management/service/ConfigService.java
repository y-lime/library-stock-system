package com.library.management.service;

import com.library.management.mapper.ConfigMapper;
import com.library.management.model.SystemConfig;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * システム設定管理サービス
 * 
 * システム設定の取得・更新・バリデーションを担当します。
 * Requirements: 15.1, 15.2, 15.3, 15.4, 15.5
 */
@Service
@Transactional
public class ConfigService {
    
    private final ConfigMapper configMapper;
    private final Validator validator;
    
    @Autowired
    public ConfigService(ConfigMapper configMapper, Validator validator) {
        this.configMapper = configMapper;
        this.validator = validator;
    }
    
    /**
     * システム設定を取得する
     * 
     * @return システム設定、見つからない場合はデフォルト設定を返す
     * @throws RuntimeException データアクセスエラーが発生した場合
     */
    @Transactional(readOnly = true)
    public SystemConfig getConfig() {
        try {
            SystemConfig config = configMapper.selectConfig();
            if (config == null) {
                // デフォルト設定を返す
                config = createDefaultConfig();
            }
            return config;
        } catch (Exception e) {
            throw new RuntimeException("システム設定の取得に失敗しました", e);
        }
    }
    
    /**
     * システム設定を更新する
     * 
     * @param config 更新するシステム設定
     * @param updatedBy 更新者
     * @return 更新されたシステム設定
     * @throws IllegalArgumentException バリデーションエラーが発生した場合
     * @throws RuntimeException データアクセスエラーが発生した場合
     */
    public SystemConfig updateConfig(SystemConfig config, String updatedBy) {
        if (config == null) {
            throw new IllegalArgumentException("システム設定がnullです");
        }
        
        if (updatedBy == null || updatedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("更新者が指定されていません");
        }
        
        // バリデーション実行
        validateConfig(config);
        
        try {
            // 更新情報を設定
            config.setId(1L); // 固定値
            config.setUpdatedAt(LocalDateTime.now());
            config.setUpdatedBy(updatedBy.trim());
            
            // データベース更新
            configMapper.update(config);
            
            // 更新後の設定を取得して返す
            return getConfig();
            
        } catch (Exception e) {
            throw new RuntimeException("システム設定の更新に失敗しました", e);
        }
    }
    
    /**
     * システム設定のバリデーションを実行する
     * 
     * @param config バリデーション対象のシステム設定
     * @throws IllegalArgumentException バリデーションエラーが発生した場合
     */
    private void validateConfig(SystemConfig config) {
        Set<ConstraintViolation<SystemConfig>> violations = validator.validate(config);
        
        if (!violations.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("バリデーションエラー: ");
            for (ConstraintViolation<SystemConfig> violation : violations) {
                errorMessage.append(violation.getMessage()).append("; ");
            }
            throw new IllegalArgumentException(errorMessage.toString());
        }
        
        // 追加のビジネスルールバリデーション
        validateMaxLoanLimit(config.getMaxLoanLimit());
        validateLoanPeriodDays(config.getLoanPeriodDays());
    }
    
    /**
     * 最大貸出数のバリデーション
     * Requirements: 15.2
     * 
     * @param maxLoanLimit 最大貸出数
     * @throws IllegalArgumentException 無効な値の場合
     */
    private void validateMaxLoanLimit(Integer maxLoanLimit) {
        if (maxLoanLimit == null) {
            throw new IllegalArgumentException("最大貸出数が指定されていません");
        }
        
        if (maxLoanLimit <= 0) {
            throw new IllegalArgumentException("最大貸出数は1以上である必要があります");
        }
        
        if (maxLoanLimit > 100) {
            throw new IllegalArgumentException("最大貸出数は100以下である必要があります");
        }
    }
    
    /**
     * 貸出期間のバリデーション
     * Requirements: 15.4
     * 
     * @param loanPeriodDays 貸出期間（日数）
     * @throws IllegalArgumentException 無効な値の場合
     */
    private void validateLoanPeriodDays(Integer loanPeriodDays) {
        if (loanPeriodDays == null) {
            throw new IllegalArgumentException("貸出期間が指定されていません");
        }
        
        if (loanPeriodDays <= 0) {
            throw new IllegalArgumentException("貸出期間は1日以上である必要があります");
        }
        
        if (loanPeriodDays > 365) {
            throw new IllegalArgumentException("貸出期間は365日以下である必要があります");
        }
    }
    
    /**
     * デフォルトのシステム設定を作成する
     * 
     * @return デフォルトのシステム設定
     */
    private SystemConfig createDefaultConfig() {
        SystemConfig config = new SystemConfig();
        config.setId(1L);
        config.setMaxLoanLimit(5); // デフォルト: 5冊
        config.setLoanPeriodDays(14); // デフォルト: 14日
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("system");
        return config;
    }
}