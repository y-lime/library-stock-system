package com.library.management.controller;

import com.library.management.model.SystemConfig;
import com.library.management.service.ConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ConfigControllerのユニットテスト
 * Requirements: 15.1, 15.2, 15.3, 15.4
 */
@ExtendWith(MockitoExtension.class)
class ConfigControllerTest {
    
    @Mock
    private ConfigService configService;
    
    @InjectMocks
    private ConfigController configController;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(configController).build();
    }
    
    /**
     * GET /config - 正常系
     * システム設定画面が正常に表示されることを確認
     */
    @Test
    void testShowConfigForm_Success() throws Exception {
        // Arrange
        SystemConfig config = new SystemConfig();
        config.setId(1L);
        config.setMaxLoanLimit(5);
        config.setLoanPeriodDays(14);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("system");
        
        when(configService.getConfig()).thenReturn(config);
        
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().attributeExists("config"))
                .andExpect(model().attribute("config", config));
        
        verify(configService, times(1)).getConfig();
    }
    
    /**
     * GET /config - エラー処理
     * サービス層でエラーが発生した場合のエラーハンドリングを確認
     */
    @Test
    void testShowConfigForm_ServiceError() throws Exception {
        // Arrange
        when(configService.getConfig()).thenThrow(new RuntimeException("Database error"));
        
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attributeExists("config"));
        
        verify(configService, times(1)).getConfig();
    }
    
    /**
     * POST /config - 正常系
     * システム設定が正常に更新されることを確認
     */
    @Test
    void testUpdateConfig_Success() throws Exception {
        // Arrange
        SystemConfig updatedConfig = new SystemConfig();
        updatedConfig.setId(1L);
        updatedConfig.setMaxLoanLimit(10);
        updatedConfig.setLoanPeriodDays(21);
        updatedConfig.setUpdatedAt(LocalDateTime.now());
        updatedConfig.setUpdatedBy("librarian");
        
        when(configService.updateConfig(any(SystemConfig.class), anyString()))
                .thenReturn(updatedConfig);
        
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "10")
                        .param("loanPeriodDays", "21"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/config"))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(configService, times(1)).updateConfig(any(SystemConfig.class), eq("librarian"));
    }
    
    /**
     * POST /config - バリデーションエラー（最大貸出数が0以下）
     * Requirements: 15.2
     */
    @Test
    void testUpdateConfig_ValidationError_MaxLoanLimitTooLow() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "0")
                        .param("loanPeriodDays", "14"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, never()).updateConfig(any(), anyString());
    }
    
    /**
     * POST /config - バリデーションエラー（最大貸出数が100を超える）
     * Requirements: 15.2
     */
    @Test
    void testUpdateConfig_ValidationError_MaxLoanLimitTooHigh() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "101")
                        .param("loanPeriodDays", "14"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, never()).updateConfig(any(), anyString());
    }
    
    /**
     * POST /config - バリデーションエラー（貸出期間が0以下）
     * Requirements: 15.4
     */
    @Test
    void testUpdateConfig_ValidationError_LoanPeriodTooLow() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "5")
                        .param("loanPeriodDays", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, never()).updateConfig(any(), anyString());
    }
    
    /**
     * POST /config - バリデーションエラー（貸出期間が365を超える）
     * Requirements: 15.4
     */
    @Test
    void testUpdateConfig_ValidationError_LoanPeriodTooHigh() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "5")
                        .param("loanPeriodDays", "366"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, never()).updateConfig(any(), anyString());
    }
    
    /**
     * POST /config - サービス層のビジネスルールエラー
     */
    @Test
    void testUpdateConfig_ServiceError_IllegalArgument() throws Exception {
        // Arrange
        when(configService.updateConfig(any(SystemConfig.class), anyString()))
                .thenThrow(new IllegalArgumentException("無効な設定値です"));
        
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "5")
                        .param("loanPeriodDays", "14"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, times(1)).updateConfig(any(SystemConfig.class), eq("librarian"));
    }
    
    /**
     * POST /config - サービス層の一般的なエラー
     */
    @Test
    void testUpdateConfig_ServiceError_RuntimeException() throws Exception {
        // Arrange
        when(configService.updateConfig(any(SystemConfig.class), anyString()))
                .thenThrow(new RuntimeException("Database error"));
        
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "5")
                        .param("loanPeriodDays", "14"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().hasErrors());
        
        verify(configService, times(1)).updateConfig(any(SystemConfig.class), eq("librarian"));
    }
    
    /**
     * POST /config - 境界値テスト（最小値）
     * 最大貸出数=1、貸出期間=1で正常に更新されることを確認
     */
    @Test
    void testUpdateConfig_BoundaryValues_Minimum() throws Exception {
        // Arrange
        SystemConfig updatedConfig = new SystemConfig();
        updatedConfig.setId(1L);
        updatedConfig.setMaxLoanLimit(1);
        updatedConfig.setLoanPeriodDays(1);
        updatedConfig.setUpdatedAt(LocalDateTime.now());
        updatedConfig.setUpdatedBy("librarian");
        
        when(configService.updateConfig(any(SystemConfig.class), anyString()))
                .thenReturn(updatedConfig);
        
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "1")
                        .param("loanPeriodDays", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/config"));
        
        verify(configService, times(1)).updateConfig(any(SystemConfig.class), eq("librarian"));
    }
    
    /**
     * POST /config - 境界値テスト（最大値）
     * 最大貸出数=100、貸出期間=365で正常に更新されることを確認
     */
    @Test
    void testUpdateConfig_BoundaryValues_Maximum() throws Exception {
        // Arrange
        SystemConfig updatedConfig = new SystemConfig();
        updatedConfig.setId(1L);
        updatedConfig.setMaxLoanLimit(100);
        updatedConfig.setLoanPeriodDays(365);
        updatedConfig.setUpdatedAt(LocalDateTime.now());
        updatedConfig.setUpdatedBy("librarian");
        
        when(configService.updateConfig(any(SystemConfig.class), anyString()))
                .thenReturn(updatedConfig);
        
        // Act & Assert
        mockMvc.perform(post("/config")
                        .param("maxLoanLimit", "100")
                        .param("loanPeriodDays", "365"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/config"));
        
        verify(configService, times(1)).updateConfig(any(SystemConfig.class), eq("librarian"));
    }
}
