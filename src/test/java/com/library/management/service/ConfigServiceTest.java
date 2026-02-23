package com.library.management.service;

import com.library.management.mapper.ConfigMapper;
import com.library.management.model.SystemConfig;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ConfigServiceのユニットテスト
 */
@ExtendWith(MockitoExtension.class)
class ConfigServiceTest {
    
    @Mock
    private ConfigMapper configMapper;
    
    @Mock
    private Validator validator;
    
    @InjectMocks
    private ConfigService configService;
    
    private SystemConfig validConfig;
    
    @BeforeEach
    void setUp() {
        validConfig = new SystemConfig();
        validConfig.setId(1L);
        validConfig.setMaxLoanLimit(5);
        validConfig.setLoanPeriodDays(14);
        validConfig.setUpdatedAt(LocalDateTime.now());
        validConfig.setUpdatedBy("test-user");
    }
    
    @Test
    @DisplayName("getConfig - 正常系: 設定が存在する場合")
    void getConfig_Success_WhenConfigExists() {
        // Given
        when(configMapper.selectConfig()).thenReturn(validConfig);
        
        // When
        SystemConfig result = configService.getConfig();
        
        // Then
        assertNotNull(result);
        assertEquals(validConfig.getId(), result.getId());
        assertEquals(validConfig.getMaxLoanLimit(), result.getMaxLoanLimit());
        assertEquals(validConfig.getLoanPeriodDays(), result.getLoanPeriodDays());
        verify(configMapper).selectConfig();
    }
    
    @Test
    @DisplayName("getConfig - 正常系: 設定が存在しない場合はデフォルト設定を返す")
    void getConfig_Success_WhenConfigNotExists_ReturnsDefault() {
        // Given
        when(configMapper.selectConfig()).thenReturn(null);
        
        // When
        SystemConfig result = configService.getConfig();
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(5, result.getMaxLoanLimit()); // デフォルト値
        assertEquals(14, result.getLoanPeriodDays()); // デフォルト値
        assertEquals("system", result.getUpdatedBy());
        verify(configMapper).selectConfig();
    }
    
    @Test
    @DisplayName("getConfig - 異常系: データアクセスエラー")
    void getConfig_ThrowsException_WhenDataAccessError() {
        // Given
        when(configMapper.selectConfig()).thenThrow(new RuntimeException("DB Error"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> configService.getConfig());
        assertEquals("システム設定の取得に失敗しました", exception.getMessage());
    }
    
    @Test
    @DisplayName("updateConfig - 正常系: 有効な設定で更新成功")
    void updateConfig_Success_WithValidConfig() {
        // Given
        SystemConfig updateConfig = new SystemConfig();
        updateConfig.setMaxLoanLimit(10);
        updateConfig.setLoanPeriodDays(21);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        when(configMapper.selectConfig()).thenReturn(validConfig);
        
        // When
        SystemConfig result = configService.updateConfig(updateConfig, "admin");
        
        // Then
        assertNotNull(result);
        verify(validator).validate(updateConfig);
        verify(configMapper).update(any(SystemConfig.class));
        verify(configMapper).selectConfig();
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: configがnull")
    void updateConfig_ThrowsException_WhenConfigIsNull() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(null, "admin"));
        assertEquals("システム設定がnullです", exception.getMessage());
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: updatedByがnull")
    void updateConfig_ThrowsException_WhenUpdatedByIsNull() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(validConfig, null));
        assertEquals("更新者が指定されていません", exception.getMessage());
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: updatedByが空文字")
    void updateConfig_ThrowsException_WhenUpdatedByIsEmpty() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(validConfig, "   "));
        assertEquals("更新者が指定されていません", exception.getMessage());
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: バリデーションエラー")
    void updateConfig_ThrowsException_WhenValidationFails() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(0); // 無効な値
        invalidConfig.setLoanPeriodDays(14);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("最大貸出数は1以上である必要があります"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 最大貸出数が0以下")
    void updateConfig_ThrowsException_WhenMaxLoanLimitIsZeroOrNegative() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(-1);
        invalidConfig.setLoanPeriodDays(14);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("最大貸出数は1以上である必要があります"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 最大貸出数が100を超える")
    void updateConfig_ThrowsException_WhenMaxLoanLimitExceeds100() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(101);
        invalidConfig.setLoanPeriodDays(14);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("最大貸出数は100以下である必要があります"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 貸出期間が0以下")
    void updateConfig_ThrowsException_WhenLoanPeriodIsZeroOrNegative() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(5);
        invalidConfig.setLoanPeriodDays(0);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("貸出期間は1日以上である必要があります"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 貸出期間が365を超える")
    void updateConfig_ThrowsException_WhenLoanPeriodExceeds365() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(5);
        invalidConfig.setLoanPeriodDays(366);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("貸出期間は365日以下である必要があります"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 最大貸出数がnull")
    void updateConfig_ThrowsException_WhenMaxLoanLimitIsNull() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(null);
        invalidConfig.setLoanPeriodDays(14);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("最大貸出数が指定されていません"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: 貸出期間がnull")
    void updateConfig_ThrowsException_WhenLoanPeriodIsNull() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(5);
        invalidConfig.setLoanPeriodDays(null);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("貸出期間が指定されていません"));
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: データアクセスエラー")
    void updateConfig_ThrowsException_WhenDataAccessError() {
        // Given
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        doThrow(new RuntimeException("DB Error")).when(configMapper).update(any(SystemConfig.class));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> configService.updateConfig(validConfig, "admin"));
        assertEquals("システム設定の更新に失敗しました", exception.getMessage());
    }
    
    @Test
    @DisplayName("updateConfig - 異常系: Bean Validationエラー")
    void updateConfig_ThrowsException_WhenBeanValidationFails() {
        // Given
        SystemConfig invalidConfig = new SystemConfig();
        invalidConfig.setMaxLoanLimit(5);
        invalidConfig.setLoanPeriodDays(14);
        
        Set<ConstraintViolation<SystemConfig>> violations = new HashSet<>();
        ConstraintViolation<SystemConfig> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("テストバリデーションエラー");
        violations.add(violation);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(violations);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> configService.updateConfig(invalidConfig, "admin"));
        assertTrue(exception.getMessage().contains("バリデーションエラー"));
        assertTrue(exception.getMessage().contains("テストバリデーションエラー"));
    }
    
    @Test
    @DisplayName("updateConfig - 正常系: 更新日時と更新者が正しく設定される")
    void updateConfig_Success_SetsUpdatedAtAndUpdatedBy() {
        // Given
        SystemConfig updateConfig = new SystemConfig();
        updateConfig.setMaxLoanLimit(10);
        updateConfig.setLoanPeriodDays(21);
        
        when(validator.validate(any(SystemConfig.class))).thenReturn(new HashSet<>());
        when(configMapper.selectConfig()).thenReturn(validConfig);
        
        // When
        configService.updateConfig(updateConfig, "admin");
        
        // Then
        verify(configMapper).update(argThat(config -> {
            assertEquals(1L, config.getId());
            assertEquals("admin", config.getUpdatedBy());
            assertNotNull(config.getUpdatedAt());
            return true;
        }));
    }
}