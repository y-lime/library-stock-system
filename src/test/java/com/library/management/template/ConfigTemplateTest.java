package com.library.management.template;

import com.library.management.controller.ConfigController;
import com.library.management.model.SystemConfig;
import com.library.management.service.ConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * システム設定テンプレートの統合テスト
 * テンプレートが正しくレンダリングされることを確認
 * Requirements: 15.1, 15.2, 15.3, 15.4
 */
@WebMvcTest(ConfigController.class)
class ConfigTemplateTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ConfigService configService;
    
    /**
     * システム設定画面のテンプレートが正しくレンダリングされることを確認
     */
    @Test
    void testConfigFormTemplate() throws Exception {
        // Arrange
        SystemConfig config = createTestConfig();
        when(configService.getConfig()).thenReturn(config);
        
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().attributeExists("config"))
                .andExpect(model().attribute("config", config));
    }
    
    /**
     * システム設定画面でエラーが発生した場合のテンプレートレンダリングを確認
     */
    @Test
    void testConfigFormTemplate_WithError() throws Exception {
        // Arrange
        when(configService.getConfig()).thenThrow(new RuntimeException("Database error"));
        
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(view().name("config/form"))
                .andExpect(model().attributeExists("config"))
                .andExpect(model().attributeExists("errorMessage"));
    }
    
    private SystemConfig createTestConfig() {
        SystemConfig config = new SystemConfig();
        config.setId(1L);
        config.setMaxLoanLimit(5);
        config.setLoanPeriodDays(14);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("system");
        return config;
    }
}
