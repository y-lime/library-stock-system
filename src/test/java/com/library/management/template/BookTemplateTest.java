package com.library.management.template;

import com.library.management.controller.BookController;
import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 蔵書管理テンプレートの統合テスト
 * テンプレートが正しくレンダリングされることを確認
 */
@WebMvcTest(BookController.class)
class BookTemplateTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private BookService bookService;
    
    @Test
    void testBookListTemplate() throws Exception {
        // Arrange
        Book book = createTestBook();
        when(bookService.findAll()).thenReturn(Arrays.asList(book));
        
        // Act & Assert
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"))
                .andExpect(model().attributeExists("books"));
    }
    
    @Test
    void testBookFormTemplate_New() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/books/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("isEdit", false));
    }
    
    @Test
    void testBookDetailTemplate() throws Exception {
        // Arrange
        Book book = createTestBook();
        UUID bookId = book.getId();
        when(bookService.findById(bookId)).thenReturn(book);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("total_count", 5);
        summary.put("available_count", 3);
        summary.put("loaned_count", 1);
        summary.put("decommissioned_count", 1);
        when(bookService.getInventorySummary(any())).thenReturn(summary);
        
        // Act & Assert
        mockMvc.perform(get("/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(view().name("books/detail"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attributeExists("inventorySummary"));
    }
    
    @Test
    void testBookFormTemplate_Edit() throws Exception {
        // Arrange
        Book book = createTestBook();
        UUID bookId = book.getId();
        when(bookService.findById(bookId)).thenReturn(book);
        
        // Act & Assert
        mockMvc.perform(get("/books/" + bookId + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("isEdit", true));
    }
    
    private Book createTestBook() {
        Book book = new Book();
        book.setId(UUID.randomUUID());
        book.setTitle("テスト書籍");
        book.setAuthor("テスト著者");
        book.setIsbn("1234567890");
        book.setPublisher("テスト出版社");
        book.setPublishYear(2024);
        book.setStatus(BookStatus.AVAILABLE);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        return book;
    }
}
