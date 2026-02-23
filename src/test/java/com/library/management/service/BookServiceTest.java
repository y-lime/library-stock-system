package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BookServiceのユニットテスト
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    
    @Mock
    private BookMapper bookMapper;
    
    @Mock
    private Validator validator;
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService(bookMapper, validator);
    }
    
    @Test
    void testRegisterBook_Success() {
        // Given
        Book book = new Book();
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // When
        Book result = bookService.registerBook(book);
        
        // Then
        assertNotNull(result.getId());
        assertEquals(BookStatus.AVAILABLE, result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
        assertEquals("Test Title", result.getTitle());
        assertEquals("Test Author", result.getAuthor());
        
        verify(bookMapper).insert(any(Book.class));
    }
    
    @Test
    void testRegisterBook_ValidationError() {
        // Given
        Book book = new Book();
        book.setTitle("");
        book.setAuthor("Test Author");
        
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> bookService.registerBook(book)
        );
        
        assertTrue(exception.getMessage().contains("タイトルは必須です"));
        verify(bookMapper, never()).insert(any(Book.class));
    }
    
    @Test
    void testFindById_Success() {
        // Given
        UUID id = UUID.randomUUID();
        Book book = new Book();
        book.setId(id);
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        
        when(bookMapper.selectById(id)).thenReturn(book);
        
        // When
        Book result = bookService.findById(id);
        
        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Test Title", result.getTitle());
        
        verify(bookMapper).selectById(id);
    }
    
    @Test
    void testFindById_NotFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(bookMapper.selectById(id)).thenReturn(null);
        
        // When
        Book result = bookService.findById(id);
        
        // Then
        assertNull(result);
        verify(bookMapper).selectById(id);
    }
    
    @Test
    void testFindByTitle_Success() {
        // Given
        String title = "Test";
        List<Book> books = Arrays.asList(new Book(), new Book());
        
        when(bookMapper.selectByTitleLike(title)).thenReturn(books);
        
        // When
        List<Book> result = bookService.findByTitle(title);
        
        // Then
        assertEquals(2, result.size());
        verify(bookMapper).selectByTitleLike(title);
    }
    
    @Test
    void testFindByTitle_EmptyInput() {
        // When
        List<Book> result = bookService.findByTitle("");
        
        // Then
        assertTrue(result.isEmpty());
        verify(bookMapper, never()).selectByTitleLike(any());
    }
    
    @Test
    void testUpdateBook_Success() {
        // Given
        UUID id = UUID.randomUUID();
        Book existingBook = new Book();
        existingBook.setId(id);
        existingBook.setTitle("Old Title");
        existingBook.setAuthor("Old Author");
        existingBook.setStatus(BookStatus.AVAILABLE);
        existingBook.setCreatedAt(LocalDateTime.now().minusDays(1));
        
        Book updateBook = new Book();
        updateBook.setId(id);
        updateBook.setTitle("New Title");
        updateBook.setAuthor("New Author");
        
        when(bookMapper.selectById(id)).thenReturn(existingBook);
        when(validator.validate(any(Book.class))).thenReturn(Collections.emptySet());
        
        // When
        Book result = bookService.updateBook(updateBook);
        
        // Then
        assertEquals("New Title", result.getTitle());
        assertEquals("New Author", result.getAuthor());
        assertEquals(BookStatus.AVAILABLE, result.getStatus());
        assertNotNull(result.getUpdatedAt());
        
        verify(bookMapper).update(any(Book.class));
    }
    
    @Test
    void testDecommissionBook_Success() {
        // Given
        UUID id = UUID.randomUUID();
        Book book = new Book();
        book.setId(id);
        book.setStatus(BookStatus.AVAILABLE);
        
        when(bookMapper.selectById(id)).thenReturn(book);
        
        // When
        bookService.decommissionBook(id, "Test reason");
        
        // Then
        verify(bookMapper).update(any(Book.class));
    }
    
    @Test
    void testDecommissionBook_LoanedBook() {
        // Given
        UUID id = UUID.randomUUID();
        Book book = new Book();
        book.setId(id);
        book.setStatus(BookStatus.LOANED);
        
        when(bookMapper.selectById(id)).thenReturn(book);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> bookService.decommissionBook(id, "Test reason")
        );
        
        assertTrue(exception.getMessage().contains("貸出中の蔵書は除籍できません"));
        verify(bookMapper, never()).update(any(Book.class));
    }
    
    @Test
    void testGetInventorySummary_Success() {
        // Given
        String isbn = "1234567890";
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCount", 5L);
        summary.put("availableCount", 3L);
        summary.put("loanedCount", 1L);
        summary.put("decommissionedCount", 1L);
        
        when(bookMapper.selectInventorySummaryByIsbn(isbn)).thenReturn(summary);
        
        // When
        Map<String, Object> result = bookService.getInventorySummary(isbn);
        
        // Then
        assertEquals(5L, result.get("totalCount"));
        assertEquals(3L, result.get("availableCount"));
        assertEquals(1L, result.get("loanedCount"));
        assertEquals(1L, result.get("decommissionedCount"));
        
        verify(bookMapper).selectInventorySummaryByIsbn(isbn);
    }
    
    @Test
    void testGetInventorySummary_EmptyInput() {
        // When
        Map<String, Object> result = bookService.getInventorySummary("");
        
        // Then
        assertEquals(0L, result.get("totalCount"));
        assertEquals(0L, result.get("availableCount"));
        assertEquals(0L, result.get("loanedCount"));
        assertEquals(0L, result.get("decommissionedCount"));
        
        verify(bookMapper, never()).selectInventorySummaryByIsbn(any());
    }
}