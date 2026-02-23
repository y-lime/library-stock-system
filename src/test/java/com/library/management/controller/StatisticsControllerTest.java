package com.library.management.controller;

import com.library.management.service.StatisticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * StatisticsControllerのユニットテスト
 */
@ExtendWith(MockitoExtension.class)
class StatisticsControllerTest {
    
    @Mock
    private StatisticsService statisticsService;
    
    @Mock
    private Model model;
    
    @InjectMocks
    private StatisticsController statisticsController;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(statisticsController).build();
    }
    
    @Test
    void testShowStatistics_Success_ReturnsStatisticsView() {
        // Arrange
        Map<String, Object> allStatistics = new HashMap<>();
        
        Map<String, Long> bookStats = new HashMap<>();
        bookStats.put("totalCount", 100L);
        bookStats.put("availableCount", 70L);
        bookStats.put("loanedCount", 25L);
        bookStats.put("decommissionedCount", 5L);
        
        Map<String, Long> patronStats = new HashMap<>();
        patronStats.put("totalCount", 50L);
        patronStats.put("activeCount", 45L);
        patronStats.put("inactiveCount", 5L);
        
        Map<String, Long> loanStats = new HashMap<>();
        loanStats.put("totalLoansCount", 200L);
        loanStats.put("activeLoansCount", 25L);
        loanStats.put("returnedLoansCount", 175L);
        
        Map<String, Long> overdueStats = new HashMap<>();
        overdueStats.put("overdueCount", 3L);
        
        allStatistics.put("bookStatistics", bookStats);
        allStatistics.put("patronStatistics", patronStats);
        allStatistics.put("loanStatistics", loanStats);
        allStatistics.put("overdueStatistics", overdueStats);
        allStatistics.put("generatedAt", "2024-01-15");
        
        when(statisticsService.getAllStatistics()).thenReturn(allStatistics);
        
        // Act
        String viewName = statisticsController.showStatistics(model);
        
        // Assert
        assertEquals("statistics/dashboard", viewName);
        verify(statisticsService).getAllStatistics();
        verify(model).addAttribute("bookStatistics", bookStats);
        verify(model).addAttribute("patronStatistics", patronStats);
        verify(model).addAttribute("loanStatistics", loanStats);
        verify(model).addAttribute("overdueStatistics", overdueStats);
        verify(model).addAttribute("generatedAt", "2024-01-15");
        verify(model, never()).addAttribute(eq("errorMessage"), anyString());
    }
    
    @Test
    void testShowStatistics_WithError_ReturnsStatisticsViewWithErrorMessage() {
        // Arrange
        Map<String, Object> allStatistics = new HashMap<>();
        allStatistics.put("bookStatistics", new HashMap<String, Long>());
        allStatistics.put("patronStatistics", new HashMap<String, Long>());
        allStatistics.put("loanStatistics", new HashMap<String, Long>());
        allStatistics.put("overdueStatistics", new HashMap<String, Long>());
        allStatistics.put("generatedAt", "2024-01-15");
        allStatistics.put("error", "統計の取得中にエラーが発生しました");
        
        when(statisticsService.getAllStatistics()).thenReturn(allStatistics);
        
        // Act
        String viewName = statisticsController.showStatistics(model);
        
        // Assert
        assertEquals("statistics/dashboard", viewName);
        verify(statisticsService).getAllStatistics();
        verify(model).addAttribute("errorMessage", "統計の取得中にエラーが発生しました");
    }
    
    @Test
    void testShowStatistics_ServiceThrowsException_ReturnsStatisticsViewWithError() {
        // Arrange
        when(statisticsService.getAllStatistics())
            .thenThrow(new RuntimeException("Database connection error"));
        
        // Act
        String viewName = statisticsController.showStatistics(model);
        
        // Assert
        assertEquals("statistics/dashboard", viewName);
        verify(statisticsService).getAllStatistics();
        verify(model).addAttribute(eq("errorMessage"), contains("エラーが発生しました"));
        verify(model).addAttribute("bookStatistics", Map.of());
        verify(model).addAttribute("patronStatistics", Map.of());
        verify(model).addAttribute("loanStatistics", Map.of());
        verify(model).addAttribute("overdueStatistics", Map.of());
    }
    
    @Test
    void testShowStatistics_EmptyStatistics_ReturnsStatisticsView() {
        // Arrange
        Map<String, Object> allStatistics = new HashMap<>();
        allStatistics.put("bookStatistics", new HashMap<String, Long>());
        allStatistics.put("patronStatistics", new HashMap<String, Long>());
        allStatistics.put("loanStatistics", new HashMap<String, Long>());
        allStatistics.put("overdueStatistics", new HashMap<String, Long>());
        allStatistics.put("generatedAt", "2024-01-15");
        
        when(statisticsService.getAllStatistics()).thenReturn(allStatistics);
        
        // Act
        String viewName = statisticsController.showStatistics(model);
        
        // Assert
        assertEquals("statistics/dashboard", viewName);
        verify(statisticsService).getAllStatistics();
        verify(model).addAttribute(eq("bookStatistics"), any(Map.class));
        verify(model).addAttribute(eq("patronStatistics"), any(Map.class));
        verify(model).addAttribute(eq("loanStatistics"), any(Map.class));
        verify(model).addAttribute(eq("overdueStatistics"), any(Map.class));
    }
}
