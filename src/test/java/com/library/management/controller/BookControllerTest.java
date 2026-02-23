package com.library.management.controller;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * BookControllerのユニットテスト
 */
@ExtendWith(MockitoExtension.class)
class BookControllerTest {
    
    @Mock
    private BookService bookService;
    
    @Mock
    private Model model;
    
    @Mock
    private BindingResult bindingResult;
    
    @Mock
    private RedirectAttributes redirectAttributes;
    
    @InjectMocks
    private BookController bookController;
    
    private MockMvc mockMvc;
    
    private Book testBook;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController).build();
        
        // テスト用の蔵書を作成
        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("1234567890");
        testBook.setPublisher("Test Publisher");
        testBook.setPublishYear(2024);
        testBook.setStatus(BookStatus.AVAILABLE);
        testBook.setCreatedAt(LocalDateTime.now());
        testBook.setUpdatedAt(LocalDateTime.now());
    }
    
    @Test
    void testListBooks_NoSearch_ReturnsAllBooks() {
        // Arrange
        List<Book> books = Arrays.asList(testBook);
        when(bookService.findAll()).thenReturn(books);
        
        // Act
        String viewName = bookController.listBooks(null, null, model);
        
        // Assert
        assertEquals("books/list", viewName);
        verify(bookService).findAll();
        verify(model).addAttribute("books", books);
    }
    
    @Test
    void testListBooks_SearchByTitle_ReturnsMatchingBooks() {
        // Arrange
        List<Book> books = Arrays.asList(testBook);
        when(bookService.findByTitle("Test")).thenReturn(books);
        
        // Act
        String viewName = bookController.listBooks("title", "Test", model);
        
        // Assert
        assertEquals("books/list", viewName);
        verify(bookService).findByTitle("Test");
        verify(model).addAttribute("books", books);
        verify(model).addAttribute("searchType", "title");
        verify(model).addAttribute("searchQuery", "Test");
    }
    
    @Test
    void testListBooks_SearchByAuthor_ReturnsMatchingBooks() {
        // Arrange
        List<Book> books = Arrays.asList(testBook);
        when(bookService.findByAuthor("Author")).thenReturn(books);
        
        // Act
        String viewName = bookController.listBooks("author", "Author", model);
        
        // Assert
        assertEquals("books/list", viewName);
        verify(bookService).findByAuthor("Author");
        verify(model).addAttribute("books", books);
        verify(model).addAttribute("searchType", "author");
    }
    
    @Test
    void testListBooks_SearchByIsbn_ReturnsMatchingBooksWithSummary() {
        // Arrange
        List<Book> books = Arrays.asList(testBook);
        Map<String, Object> summary = new HashMap<>();
        summary.put("total_count", 1L);
        summary.put("available_count", 1L);
        
        when(bookService.findByIsbn("1234567890")).thenReturn(books);
        when(bookService.getInventorySummary("1234567890")).thenReturn(summary);
        
        // Act
        String viewName = bookController.listBooks("isbn", "1234567890", model);
        
        // Assert
        assertEquals("books/list", viewName);
        verify(bookService).findByIsbn("1234567890");
        verify(bookService).getInventorySummary("1234567890");
        verify(model).addAttribute("books", books);
        verify(model).addAttribute("inventorySummary", summary);
    }
    
    @Test
    void testListBooks_ServiceThrowsException_ReturnsErrorMessage() {
        // Arrange
        when(bookService.findAll()).thenThrow(new RuntimeException("Database error"));
        
        // Act
        String viewName = bookController.listBooks(null, null, model);
        
        // Assert
        assertEquals("books/list", viewName);
        verify(model).addAttribute(eq("errorMessage"), contains("エラーが発生しました"));
        verify(model).addAttribute("books", List.of());
    }
    
    @Test
    void testNewBookForm_ReturnsFormView() {
        // Act
        String viewName = bookController.newBookForm(model);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(model).addAttribute(eq("book"), any(Book.class));
        verify(model).addAttribute("isEdit", false);
    }
    
    @Test
    void testCreateBook_ValidBook_RedirectsToDetail() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(bookService.registerBook(any(Book.class))).thenReturn(testBook);
        
        // Act
        String viewName = bookController.createBook(testBook, bindingResult, redirectAttributes);
        
        // Assert
        assertEquals("redirect:/books/" + testBook.getId(), viewName);
        verify(bookService).registerBook(testBook);
        verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
    }
    
    @Test
    void testCreateBook_ValidationErrors_ReturnsFormView() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(true);
        
        // Act
        String viewName = bookController.createBook(testBook, bindingResult, redirectAttributes);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(bookService, never()).registerBook(any());
    }
    
    @Test
    void testCreateBook_ServiceThrowsException_ReturnsFormWithError() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(bookService.registerBook(any(Book.class)))
            .thenThrow(new IllegalArgumentException("タイトルは必須です"));
        
        // Act
        String viewName = bookController.createBook(testBook, bindingResult, redirectAttributes);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(bindingResult).reject(eq("error.book"), anyString());
    }
    
    @Test
    void testShowBook_ValidId_ReturnsDetailView() {
        // Arrange
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        Map<String, Object> summary = new HashMap<>();
        when(bookService.getInventorySummary(testBook.getIsbn())).thenReturn(summary);
        
        // Act
        String viewName = bookController.showBook(testBook.getId().toString(), model);
        
        // Assert
        assertEquals("books/detail", viewName);
        verify(bookService).findById(testBook.getId());
        verify(model).addAttribute("book", testBook);
        verify(model).addAttribute("inventorySummary", summary);
    }
    
    @Test
    void testShowBook_BookNotFound_ReturnsErrorView() {
        // Arrange
        UUID bookId = UUID.randomUUID();
        when(bookService.findById(bookId)).thenReturn(null);
        
        // Act
        String viewName = bookController.showBook(bookId.toString(), model);
        
        // Assert
        assertEquals("error/404", viewName);
        verify(model).addAttribute(eq("errorMessage"), anyString());
    }
    
    @Test
    void testShowBook_InvalidId_ReturnsErrorView() {
        // Act
        String viewName = bookController.showBook("invalid-uuid", model);
        
        // Assert
        assertEquals("error/404", viewName);
        verify(model).addAttribute(eq("errorMessage"), contains("無効な蔵書ID"));
    }
    
    @Test
    void testEditBookForm_ValidId_ReturnsFormView() {
        // Arrange
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        
        // Act
        String viewName = bookController.editBookForm(testBook.getId().toString(), model);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(bookService).findById(testBook.getId());
        verify(model).addAttribute("book", testBook);
        verify(model).addAttribute("isEdit", true);
    }
    
    @Test
    void testEditBookForm_DecommissionedBook_ReturnsErrorView() {
        // Arrange
        testBook.setStatus(BookStatus.DECOMMISSIONED);
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        
        // Act
        String viewName = bookController.editBookForm(testBook.getId().toString(), model);
        
        // Assert
        assertEquals("error/400", viewName);
        verify(model).addAttribute(eq("errorMessage"), contains("除籍済み"));
    }
    
    @Test
    void testUpdateBook_ValidBook_RedirectsToDetail() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(bookService.updateBook(any(Book.class))).thenReturn(testBook);
        
        // Act
        String viewName = bookController.updateBook(
            testBook.getId().toString(), testBook, bindingResult, redirectAttributes, model);
        
        // Assert
        assertEquals("redirect:/books/" + testBook.getId(), viewName);
        verify(bookService).updateBook(testBook);
        verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
    }
    
    @Test
    void testUpdateBook_ValidationErrors_ReturnsFormView() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(true);
        
        // Act
        String viewName = bookController.updateBook(
            testBook.getId().toString(), testBook, bindingResult, redirectAttributes, model);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(model).addAttribute("isEdit", true);
        verify(bookService, never()).updateBook(any());
    }
    
    @Test
    void testUpdateBook_ServiceThrowsException_ReturnsFormWithError() {
        // Arrange
        when(bindingResult.hasErrors()).thenReturn(false);
        when(bookService.updateBook(any(Book.class)))
            .thenThrow(new IllegalArgumentException("蔵書が見つかりません"));
        
        // Act
        String viewName = bookController.updateBook(
            testBook.getId().toString(), testBook, bindingResult, redirectAttributes, model);
        
        // Assert
        assertEquals("books/form", viewName);
        verify(bindingResult).reject(eq("error.book"), anyString());
        verify(model).addAttribute("isEdit", true);
    }
    
    @Test
    void testDecommissionBook_ValidId_RedirectsToList() {
        // Arrange
        String reason = "破損";
        doNothing().when(bookService).decommissionBook(testBook.getId(), reason);
        
        // Act
        String viewName = bookController.decommissionBook(
            testBook.getId().toString(), reason, redirectAttributes);
        
        // Assert
        assertEquals("redirect:/books", viewName);
        verify(bookService).decommissionBook(testBook.getId(), reason);
        verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
    }
    
    @Test
    void testDecommissionBook_LoanedBook_RedirectsWithError() {
        // Arrange
        doThrow(new IllegalArgumentException("貸出中の蔵書は除籍できません"))
            .when(bookService).decommissionBook(any(UUID.class), anyString());
        
        // Act
        String viewName = bookController.decommissionBook(
            testBook.getId().toString(), "理由", redirectAttributes);
        
        // Assert
        assertEquals("redirect:/books/" + testBook.getId(), viewName);
        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), anyString());
    }
    
    @Test
    void testDecommissionBook_InvalidId_RedirectsWithError() {
        // Act
        String viewName = bookController.decommissionBook(
            "invalid-uuid", "理由", redirectAttributes);
        
        // Assert
        assertTrue(viewName.startsWith("redirect:/books/"));
        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), anyString());
    }
}
