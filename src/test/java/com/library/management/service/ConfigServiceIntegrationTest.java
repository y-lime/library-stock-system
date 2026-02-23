package com.library.management.service;

import com.library.management.mapper.ConfigMapper;
import com.library.management.model.SystemConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ConfigServiceの統合テスト
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConfigServiceIntegrationTest {
    
    @Autowired
    private ConfigService configService;
    
    @Autowired
    private ConfigMapper configMapper;
    
    @BeforeEach
    void setUp() {
        // テストデータを初期化
        SystemConfig config = new SystemConfig();
        config.setId(1L);
        config.setMaxLoanLimit(5);
        config.setLoanPeriodDays(14);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("system");
        
        // 既存のデータがあれば更新、なければ挿入
        SystemConfig existing = configMapper.selectConfig();
        if (existing == null) {
            configMapper.insert(config);
        } else {
            configMapper.update(config);
        }
    }
    
    @Test
    @DisplayName("統合テスト: 設定の取得と更新")
    void integrationTest_GetAndUpdateConfig() {
        // 初期設定を取得
        SystemConfig initialConfig = configService.getConfig();
        assertNotNull(initialConfig);
        assertEquals(1L, initialConfig.getId());
        
        // 設定を更新
        SystemConfig updateConfig = new SystemConfig();
        updateConfig.setMaxLoanLimit(10);
        updateConfig.setLoanPeriodDays(21);
        
        SystemConfig updatedConfig = configService.updateConfig(updateConfig, "integration-test");
        
        // 更新結果を検証
        assertNotNull(updatedConfig);
        assertEquals(1L, updatedConfig.getId());
        assertEquals(10, updatedConfig.getMaxLoanLimit());
        assertEquals(21, updatedConfig.getLoanPeriodDays());
        assertEquals("integration-test", updatedConfig.getUpdatedBy());
        assertNotNull(updatedConfig.getUpdatedAt());
        
        // 再度取得して永続化を確認
        SystemConfig retrievedConfig = configService.getConfig();
        assertEquals(10, retrievedConfig.getMaxLoanLimit());
        assertEquals(21, retrievedConfig.getLoanPeriodDays());
        assertEquals("integration-test", retrievedConfig.getUpdatedBy());
    }
    
    @Test
    @DisplayName("統合テスト: バリデーションエラー")
    void integrationTest_ValidationError() {
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(0); // 無効な値
        invalidConfig.setLoanPeriodDays(14);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "test"));
        
        assertTrue(exception.getMessage().contains("最大貸出数は1以上である必要があります"));
    }
    
    @Test
    @DisplayName("統合テスト: 境界値テスト - 最大貸出数")
    void integrationTest_BoundaryTest_MaxLoanLimit() {
        // 最小値（1）
        SystemConfig minConfig = new SystemConfig();
        minConfig.setMaxLoanLimit(1);
        minConfig.setLoanPeriodDays(14);
        
        SystemConfig result1 = configService.updateConfig(minConfig, "test");
        assertEquals(1, result1.getMaxLoanLimit());
        
        // 最大値（100）
        SystemConfig maxConfig = new SystemConfig();
        maxConfig.setMaxLoanLimit(100);
        maxConfig.setLoanPeriodDays(14);
        
        SystemConfig result2 = configService.updateConfig(maxConfig, "test");
        assertEquals(100, result2.getMaxLoanLimit());
    }
    
    @Test
    @DisplayName("統合テスト: 境界値テスト - 貸出期間")
    void integrationTest_BoundaryTest_LoanPeriod() {
        // 最小値（1）
        SystemConfig minConfig = new SystemConfig();
        minConfig.setMaxLoanLimit(5);
        minConfig.setLoanPeriodDays(1);
        
        SystemConfig result1 = configService.updateConfig(minConfig, "test");
        assertEquals(1, result1.getLoanPeriodDays());
        
        // 最大値（365）
        SystemConfig maxConfig = new SystemConfig();
        maxConfig.setMaxLoanLimit(5);
        maxConfig.setLoanPeriodDays(365);
        
        SystemConfig result2 = configService.updateConfig(maxConfig, "test");
        assertEquals(365, result2.getLoanPeriodDays());
    }
}