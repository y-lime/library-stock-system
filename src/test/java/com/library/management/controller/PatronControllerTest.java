package com.library.management.controller;

import com.library.management.model.Loan;
import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import com.library.management.service.LoanService;
import com.library.management.service.PatronService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PatronControllerのユニットテスト
 */
@WebMvcTest(PatronController.class)
class PatronControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private PatronService patronService;
    
    @MockBean
    private LoanService loanService;
    
    private Patron testPatron;
    private UUID testPatronId;
    
    @BeforeEach
    void setUp() {
        testPatronId = UUID.randomUUID();
        testPatron = new Patron();
        testPatron.setId(testPatronId);
        testPatron.setName("山田太郎");
        testPatron.setContact("test@example.com");
        testPatron.setAddress("東京都");
        testPatron.setStatus(PatronStatus.ACTIVE);
        testPatron.setCreatedAt(LocalDateTime.now());
        testPatron.setUpdatedAt(LocalDateTime.now());
    }
    
    @Test
    void testListPatrons_NoSearch() throws Exception {
        // Given
        List<Patron> patrons = Arrays.asList(testPatron);
        when(patronService.findAll()).thenReturn(patrons);
        
        // When & Then
        mockMvc.perform(get("/patrons"))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/list"))
                .andExpect(model().attributeExists("patrons"))
                .andExpect(model().attribute("patrons", patrons));
        
        verify(patronService).findAll();
    }
    
    @Test
    void testListPatrons_SearchByName() throws Exception {
        // Given
        String searchQuery = "山田";
        List<Patron> patrons = Arrays.asList(testPatron);
        when(patronService.findByName(searchQuery)).thenReturn(patrons);
        
        // When & Then
        mockMvc.perform(get("/patrons")
                        .param("searchType", "name")
                        .param("searchQuery", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/list"))
                .andExpect(model().attributeExists("patrons"))
                .andExpect(model().attribute("patrons", patrons))
                .andExpect(model().attribute("searchType", "name"))
                .andExpect(model().attribute("searchQuery", searchQuery));
        
        verify(patronService).findByName(searchQuery);
    }
    
    @Test
    void testListPatrons_SearchByContact() throws Exception {
        // Given
        String searchQuery = "test@example.com";
        when(patronService.findByContact(searchQuery)).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(get("/patrons")
                        .param("searchType", "contact")
                        .param("searchQuery", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/list"))
                .andExpect(model().attributeExists("patrons"))
                .andExpect(model().attribute("searchType", "contact"))
                .andExpect(model().attribute("searchQuery", searchQuery));
        
        verify(patronService).findByContact(searchQuery);
    }
    
    @Test
    void testNewPatronForm() throws Exception {
        // When & Then
        mockMvc.perform(get("/patrons/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/form"))
                .andExpect(model().attributeExists("patron"))
                .andExpect(model().attribute("isEdit", false));
    }
    
    @Test
    void testCreatePatron_Success() throws Exception {
        // Given
        when(patronService.registerPatron(any(Patron.class))).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(post("/patrons")
                        .param("name", "山田太郎")
                        .param("contact", "test@example.com")
                        .param("address", "東京都"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patrons/" + testPatronId))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(patronService).registerPatron(any(Patron.class));
    }
    
    @Test
    void testCreatePatron_ValidationError() throws Exception {
        // When & Then - 必須項目が空
        mockMvc.perform(post("/patrons")
                        .param("name", "")
                        .param("contact", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/form"))
                .andExpect(model().attributeExists("patron"));
        
        verify(patronService, never()).registerPatron(any(Patron.class));
    }
    
    @Test
    void testCreatePatron_ServiceError() throws Exception {
        // Given
        when(patronService.registerPatron(any(Patron.class)))
                .thenThrow(new IllegalArgumentException("この連絡先は既に登録されています"));
        
        // When & Then
        mockMvc.perform(post("/patrons")
                        .param("name", "山田太郎")
                        .param("contact", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/form"))
                .andExpect(model().attributeExists("patron"))
                .andExpect(model().hasErrors());
    }
    
    @Test
    void testShowPatron_Success() throws Exception {
        // Given
        when(patronService.findById(testPatronId)).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/detail"))
                .andExpect(model().attributeExists("patron"))
                .andExpect(model().attribute("patron", testPatron));
        
        verify(patronService).findById(testPatronId);
    }
    
    @Test
    void testShowPatron_NotFound() throws Exception {
        // Given
        when(patronService.findById(testPatronId)).thenReturn(null);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("errorMessage"));
        
        verify(patronService).findById(testPatronId);
    }
    
    @Test
    void testEditPatronForm_Success() throws Exception {
        // Given
        when(patronService.findById(testPatronId)).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/form"))
                .andExpect(model().attributeExists("patron"))
                .andExpect(model().attribute("patron", testPatron))
                .andExpect(model().attribute("isEdit", true));
        
        verify(patronService).findById(testPatronId);
    }
    
    @Test
    void testEditPatronForm_InactivePatron() throws Exception {
        // Given
        testPatron.setStatus(PatronStatus.INACTIVE);
        when(patronService.findById(testPatronId)).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/400"))
                .andExpect(model().attributeExists("errorMessage"));
        
        verify(patronService).findById(testPatronId);
    }
    
    @Test
    void testUpdatePatron_Success() throws Exception {
        // Given
        when(patronService.updatePatron(any(Patron.class))).thenReturn(testPatron);
        
        // When & Then
        mockMvc.perform(post("/patrons/" + testPatronId)
                        .param("name", "山田太郎")
                        .param("contact", "test@example.com")
                        .param("address", "東京都"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patrons/" + testPatronId))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(patronService).updatePatron(any(Patron.class));
    }
    
    @Test
    void testUpdatePatron_ValidationError() throws Exception {
        // When & Then - 必須項目が空
        mockMvc.perform(post("/patrons/" + testPatronId)
                        .param("name", "")
                        .param("contact", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/form"))
                .andExpect(model().attributeExists("patron"));
        
        verify(patronService, never()).updatePatron(any(Patron.class));
    }
    
    @Test
    void testDeactivatePatron_Success() throws Exception {
        // Given
        doNothing().when(patronService).deactivatePatron(eq(testPatronId), any());
        
        // When & Then
        mockMvc.perform(post("/patrons/" + testPatronId + "/deactivate")
                        .param("reason", "退会"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patrons"))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(patronService).deactivatePatron(eq(testPatronId), eq("退会"));
    }
    
    @Test
    void testDeactivatePatron_WithActiveLoans() throws Exception {
        // Given
        doThrow(new IllegalArgumentException("貸出中の書籍がある利用者は無効化できません"))
                .when(patronService).deactivatePatron(eq(testPatronId), any());
        
        // When & Then
        mockMvc.perform(post("/patrons/" + testPatronId + "/deactivate")
                        .param("reason", "退会"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patrons/" + testPatronId))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(patronService).deactivatePatron(eq(testPatronId), any());
    }
    
    @Test
    void testShowPatronLoans_Success() throws Exception {
        // Given
        List<Loan> loans = Arrays.asList(new Loan());
        when(patronService.findById(testPatronId)).thenReturn(testPatron);
        when(loanService.getPatronLoans(testPatronId)).thenReturn(loans);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId + "/loans"))
                .andExpect(status().isOk())
                .andExpect(view().name("patrons/loans"))
                .andExpect(model().attributeExists("patron"))
                .andExpect(model().attributeExists("loans"))
                .andExpect(model().attribute("patron", testPatron))
                .andExpect(model().attribute("loans", loans));
        
        verify(patronService).findById(testPatronId);
        verify(loanService).getPatronLoans(testPatronId);
    }
    
    @Test
    void testShowPatronLoans_PatronNotFound() throws Exception {
        // Given
        when(patronService.findById(testPatronId)).thenReturn(null);
        
        // When & Then
        mockMvc.perform(get("/patrons/" + testPatronId + "/loans"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("errorMessage"));
        
        verify(patronService).findById(testPatronId);
        verify(loanService, never()).getPatronLoans(any());
    }
}
