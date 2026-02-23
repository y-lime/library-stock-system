package com.library.management.service;

import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.LoanStatus;
import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatronServiceTest {
    
    @Mock
    private PatronMapper patronMapper;
    
    @Mock
    private LoanMapper loanMapper;
    
    @Mock
    private Validator validator;
    
    private PatronService patronService;
    
    @BeforeEach
    void setUp() {
        patronService = new PatronService(patronMapper, loanMapper, validator);
    }
    
    @Test
    void registerPatron_ValidPatron_Success() {
        // Arrange
        Patron patron = new Patron();
        patron.setName("田中太郎");
        patron.setContact("tanaka@example.com");
        patron.setAddress("東京都渋谷区");
        
        when(validator.validate(patron)).thenReturn(Collections.emptySet());
        when(patronMapper.selectByContact("tanaka@example.com")).thenReturn(null);
        
        // Act
        Patron result = patronService.registerPatron(patron);
        
        // Assert
        assertNotNull(result.getId());
        assertEquals("田中太郎", result.getName());
        assertEquals("tanaka@example.com", result.getContact());
        assertEquals("東京都渋谷区", result.getAddress());
        assertEquals(PatronStatus.ACTIVE, result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
        
        verify(patronMapper).insert(patron);
    }
    
    @Test
    void registerPatron_DuplicateContact_ThrowsException() {
        // Arrange
        Patron patron = new Patron();
        patron.setName("田中太郎");
        patron.setContact("tanaka@example.com");
        
        Patron existingPatron = new Patron();
        existingPatron.setId(UUID.randomUUID());
        existingPatron.setContact("tanaka@example.com");
        
        when(validator.validate(patron)).thenReturn(Collections.emptySet());
        when(patronMapper.selectByContact("tanaka@example.com")).thenReturn(existingPatron);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.registerPatron(patron)
        );
        assertEquals("この連絡先は既に登録されています", exception.getMessage());
        
        verify(patronMapper, never()).insert(any());
    }
    
    @Test
    void registerPatron_InvalidPatron_ThrowsException() {
        // Arrange
        Patron patron = new Patron();
        patron.setName("");  // 空の名前
        patron.setContact("tanaka@example.com");
        
        Set<ConstraintViolation<Patron>> violations = new HashSet<>();
        ConstraintViolation<Patron> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("氏名は必須です");
        violations.add(violation);
        
        when(validator.validate(patron)).thenReturn(violations);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.registerPatron(patron)
        );
        assertTrue(exception.getMessage().contains("氏名は必須です"));
        
        verify(patronMapper, never()).insert(any());
    }
    
    @Test
    void findById_ExistingId_ReturnsPatron() {
        // Arrange
        UUID id = UUID.randomUUID();
        Patron patron = new Patron();
        patron.setId(id);
        patron.setName("田中太郎");
        
        when(patronMapper.selectById(id)).thenReturn(patron);
        
        // Act
        Patron result = patronService.findById(id);
        
        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("田中太郎", result.getName());
    }
    
    @Test
    void findById_NonExistingId_ReturnsNull() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(patronMapper.selectById(id)).thenReturn(null);
        
        // Act
        Patron result = patronService.findById(id);
        
        // Assert
        assertNull(result);
    }
    
    @Test
    void findById_NullId_ReturnsNull() {
        // Act
        Patron result = patronService.findById(null);
        
        // Assert
        assertNull(result);
        verify(patronMapper, never()).selectById(any());
    }
    
    @Test
    void findByName_ValidName_ReturnsPatrons() {
        // Arrange
        String name = "田中";
        List<Patron> patrons = Arrays.asList(
            createPatron("田中太郎"),
            createPatron("田中花子")
        );
        
        when(patronMapper.selectByNameLike("田中")).thenReturn(patrons);
        
        // Act
        List<Patron> result = patronService.findByName(name);
        
        // Assert
        assertEquals(2, result.size());
        assertEquals("田中太郎", result.get(0).getName());
        assertEquals("田中花子", result.get(1).getName());
    }
    
    @Test
    void findByName_EmptyName_ReturnsEmptyList() {
        // Act
        List<Patron> result = patronService.findByName("");
        
        // Assert
        assertTrue(result.isEmpty());
        verify(patronMapper, never()).selectByNameLike(any());
    }
    
    @Test
    void findByContact_ValidContact_ReturnsPatron() {
        // Arrange
        String contact = "tanaka@example.com";
        Patron patron = createPatron("田中太郎");
        patron.setContact(contact);
        
        when(patronMapper.selectByContact(contact)).thenReturn(patron);
        
        // Act
        Patron result = patronService.findByContact(contact);
        
        // Assert
        assertNotNull(result);
        assertEquals(contact, result.getContact());
    }
    
    @Test
    void findByContact_EmptyContact_ReturnsNull() {
        // Act
        Patron result = patronService.findByContact("");
        
        // Assert
        assertNull(result);
        verify(patronMapper, never()).selectByContact(any());
    }
    
    @Test
    void findAll_ReturnsAllPatrons() {
        // Arrange
        List<Patron> patrons = Arrays.asList(
            createPatron("田中太郎"),
            createPatron("佐藤花子")
        );
        
        when(patronMapper.selectAll()).thenReturn(patrons);
        
        // Act
        List<Patron> result = patronService.findAll();
        
        // Assert
        assertEquals(2, result.size());
    }
    
    @Test
    void updatePatron_ValidPatron_Success() {
        // Arrange
        UUID id = UUID.randomUUID();
        Patron existingPatron = createPatron("田中太郎");
        existingPatron.setId(id);
        existingPatron.setContact("old@example.com");
        existingPatron.setCreatedAt(LocalDateTime.now().minusDays(1));
        
        Patron updatePatron = new Patron();
        updatePatron.setId(id);
        updatePatron.setName("田中次郎");
        updatePatron.setContact("new@example.com");
        updatePatron.setAddress("大阪府大阪市");
        
        when(patronMapper.selectById(id)).thenReturn(existingPatron);
        when(validator.validate(updatePatron)).thenReturn(Collections.emptySet());
        when(patronMapper.selectByContact("new@example.com")).thenReturn(null);
        
        // Act
        Patron result = patronService.updatePatron(updatePatron);
        
        // Assert
        assertEquals("田中次郎", result.getName());
        assertEquals("new@example.com", result.getContact());
        assertEquals("大阪府大阪市", result.getAddress());
        assertNotNull(result.getUpdatedAt());
        assertEquals(existingPatron.getCreatedAt(), result.getCreatedAt());
        assertEquals(existingPatron.getStatus(), result.getStatus());
        
        verify(patronMapper).update(updatePatron);
    }
    
    @Test
    void updatePatron_DuplicateContact_ThrowsException() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();
        
        Patron existingPatron = createPatron("田中太郎");
        existingPatron.setId(id);
        
        Patron otherPatron = createPatron("佐藤花子");
        otherPatron.setId(otherId);
        otherPatron.setContact("sato@example.com");
        
        Patron updatePatron = new Patron();
        updatePatron.setId(id);
        updatePatron.setName("田中太郎");
        updatePatron.setContact("sato@example.com");  // 他の利用者の連絡先
        
        when(patronMapper.selectById(id)).thenReturn(existingPatron);
        when(validator.validate(updatePatron)).thenReturn(Collections.emptySet());
        when(patronMapper.selectByContact("sato@example.com")).thenReturn(otherPatron);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.updatePatron(updatePatron)
        );
        assertEquals("この連絡先は既に他の利用者に登録されています", exception.getMessage());
        
        verify(patronMapper, never()).update(any());
    }
    
    @Test
    void updatePatron_NonExistingPatron_ThrowsException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Patron updatePatron = new Patron();
        updatePatron.setId(id);
        
        when(patronMapper.selectById(id)).thenReturn(null);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.updatePatron(updatePatron)
        );
        assertEquals("指定された利用者が見つかりません", exception.getMessage());
    }
    
    @Test
    void deactivatePatron_ValidPatron_Success() {
        // Arrange
        UUID id = UUID.randomUUID();
        Patron patron = createPatron("田中太郎");
        patron.setId(id);
        patron.setStatus(PatronStatus.ACTIVE);
        
        when(patronMapper.selectById(id)).thenReturn(patron);
        when(loanMapper.countByPatronIdAndStatus(id, LoanStatus.ACTIVE)).thenReturn(0L);
        
        // Act
        patronService.deactivatePatron(id, "退会");
        
        // Assert
        assertEquals(PatronStatus.INACTIVE, patron.getStatus());
        assertEquals("退会", patron.getDeactivationReason());
        assertNotNull(patron.getDeactivatedAt());
        assertNotNull(patron.getUpdatedAt());
        
        verify(patronMapper).update(patron);
    }
    
    @Test
    void deactivatePatron_WithActiveLoans_ThrowsException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Patron patron = createPatron("田中太郎");
        patron.setId(id);
        
        when(patronMapper.selectById(id)).thenReturn(patron);
        when(loanMapper.countByPatronIdAndStatus(id, LoanStatus.ACTIVE)).thenReturn(2L);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.deactivatePatron(id, "退会")
        );
        assertEquals("貸出中の書籍がある利用者は無効化できません", exception.getMessage());
        
        verify(patronMapper, never()).update(any());
    }
    
    @Test
    void deactivatePatron_NonExistingPatron_ThrowsException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(patronMapper.selectById(id)).thenReturn(null);
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.deactivatePatron(id, "退会")
        );
        assertEquals("指定された利用者が見つかりません", exception.getMessage());
    }
    
    @Test
    void deactivatePatron_NullId_ThrowsException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> patronService.deactivatePatron(null, "退会")
        );
        assertEquals("利用者IDは必須です", exception.getMessage());
    }
    
    private Patron createPatron(String name) {
        Patron patron = new Patron();
        patron.setId(UUID.randomUUID());
        patron.setName(name);
        patron.setContact(name.toLowerCase() + "@example.com");
        patron.setStatus(PatronStatus.ACTIVE);
        patron.setCreatedAt(LocalDateTime.now());
        patron.setUpdatedAt(LocalDateTime.now());
        return patron;
    }
}