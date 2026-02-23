package com.library.management.controller;

import com.library.management.model.*;
import com.library.management.service.BookService;
import com.library.management.service.LoanService;
import com.library.management.service.PatronService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * LoanControllerのユニットテスト
 */
@WebMvcTest(LoanController.class)
class LoanControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private LoanService loanService;
    
    @MockBean
    private BookService bookService;
    
    @MockBean
    private PatronService patronService;
    
    private Book testBook;
    private Patron testPatron;
    private Loan testLoan;
    
    @BeforeEach
    void setUp() {
        // テストデータの準備
        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setStatus(BookStatus.AVAILABLE);
        testBook.setCreatedAt(LocalDateTime.now());
        testBook.setUpdatedAt(LocalDateTime.now());
        
        testPatron = new Patron();
        testPatron.setId(UUID.randomUUID());
        testPatron.setName("Test Patron");
        testPatron.setContact("test@example.com");
        testPatron.setStatus(PatronStatus.ACTIVE);
        testPatron.setCreatedAt(LocalDateTime.now());
        testPatron.setUpdatedAt(LocalDateTime.now());
        
        testLoan = new Loan();
        testLoan.setId(UUID.randomUUID());
        testLoan.setBookId(testBook.getId());
        testLoan.setPatronId(testPatron.getId());
        testLoan.setLoanDate(LocalDate.now());
        testLoan.setDueDate(LocalDate.now().plusDays(14));
        testLoan.setStatus(LoanStatus.ACTIVE);
        testLoan.setBook(testBook);
        testLoan.setPatron(testPatron);
    }
    
    @Test
    void testLoanHistory_NoFilter() throws Exception {
        // 全体の貸出履歴を取得
        List<Loan> loans = Arrays.asList(testLoan);
        when(loanService.getLoanHistory()).thenReturn(loans);
        
        mockMvc.perform(get("/loans"))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/history"))
                .andExpect(model().attributeExists("loans"))
                .andExpect(model().attribute("loans", loans));
        
        verify(loanService, times(1)).getLoanHistory();
    }
    
    @Test
    void testLoanHistory_FilterByBook() throws Exception {
        // 蔵書IDで絞り込み
        List<Loan> loans = Arrays.asList(testLoan);
        when(loanService.getLoanHistoryByBook(testBook.getId())).thenReturn(loans);
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        
        mockMvc.perform(get("/loans")
                        .param("bookId", testBook.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/history"))
                .andExpect(model().attributeExists("loans", "book", "filterType"))
                .andExpect(model().attribute("loans", loans))
                .andExpect(model().attribute("book", testBook))
                .andExpect(model().attribute("filterType", "book"));
        
        verify(loanService, times(1)).getLoanHistoryByBook(testBook.getId());
        verify(bookService, times(1)).findById(testBook.getId());
    }
    
    @Test
    void testLoanHistory_FilterByPatron() throws Exception {
        // 利用者IDで絞り込み
        List<Loan> loans = Arrays.asList(testLoan);
        when(loanService.getLoanHistoryByPatron(testPatron.getId())).thenReturn(loans);
        when(patronService.findById(testPatron.getId())).thenReturn(testPatron);
        
        mockMvc.perform(get("/loans")
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/history"))
                .andExpect(model().attributeExists("loans", "patron", "filterType"))
                .andExpect(model().attribute("loans", loans))
                .andExpect(model().attribute("patron", testPatron))
                .andExpect(model().attribute("filterType", "patron"));
        
        verify(loanService, times(1)).getLoanHistoryByPatron(testPatron.getId());
        verify(patronService, times(1)).findById(testPatron.getId());
    }
    
    @Test
    void testLoanHistory_InvalidBookId() throws Exception {
        // 無効な蔵書ID
        mockMvc.perform(get("/loans")
                        .param("bookId", "invalid-uuid"))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/history"))
                .andExpect(model().attributeExists("errorMessage", "loans"));
    }
    
    @Test
    void testActiveLoans() throws Exception {
        // 貸出中一覧を取得
        List<Loan> activeLoans = Arrays.asList(testLoan);
        when(loanService.getActiveLoans()).thenReturn(activeLoans);
        
        mockMvc.perform(get("/loans/active"))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/active"))
                .andExpect(model().attributeExists("loans"))
                .andExpect(model().attribute("loans", activeLoans));
        
        verify(loanService, times(1)).getActiveLoans();
    }
    
    @Test
    void testNewLoanForm_NoParams() throws Exception {
        // パラメータなしで貸出画面を表示
        List<Book> books = Arrays.asList(testBook);
        List<Patron> patrons = Arrays.asList(testPatron);
        
        when(bookService.findAll()).thenReturn(books);
        when(patronService.findAll()).thenReturn(patrons);
        
        mockMvc.perform(get("/loans/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/form"))
                .andExpect(model().attributeExists("books", "patrons"))
                .andExpect(model().attribute("books", books))
                .andExpect(model().attribute("patrons", patrons));
        
        verify(bookService, times(1)).findAll();
        verify(patronService, times(1)).findAll();
    }
    
    @Test
    void testNewLoanForm_WithBookId() throws Exception {
        // 蔵書IDを指定して貸出画面を表示
        List<Book> books = Arrays.asList(testBook);
        List<Patron> patrons = Arrays.asList(testPatron);
        
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        when(bookService.findAll()).thenReturn(books);
        when(patronService.findAll()).thenReturn(patrons);
        
        mockMvc.perform(get("/loans/new")
                        .param("bookId", testBook.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/form"))
                .andExpect(model().attributeExists("selectedBook", "books", "patrons"))
                .andExpect(model().attribute("selectedBook", testBook));
        
        verify(bookService, times(1)).findById(testBook.getId());
    }
    
    @Test
    void testNewLoanForm_WithPatronId() throws Exception {
        // 利用者IDを指定して貸出画面を表示
        List<Book> books = Arrays.asList(testBook);
        List<Patron> patrons = Arrays.asList(testPatron);
        
        when(patronService.findById(testPatron.getId())).thenReturn(testPatron);
        when(bookService.findAll()).thenReturn(books);
        when(patronService.findAll()).thenReturn(patrons);
        
        mockMvc.perform(get("/loans/new")
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("loans/form"))
                .andExpect(model().attributeExists("selectedPatron", "books", "patrons"))
                .andExpect(model().attribute("selectedPatron", testPatron));
        
        verify(patronService, times(1)).findById(testPatron.getId());
    }
    
    @Test
    void testCreateLoan_Success() throws Exception {
        // 貸出処理成功
        when(loanService.loanBook(testBook.getId(), testPatron.getId())).thenReturn(testLoan);
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        when(patronService.findById(testPatron.getId())).thenReturn(testPatron);
        
        mockMvc.perform(post("/loans")
                        .param("bookId", testBook.getId().toString())
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/active"))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(loanService, times(1)).loanBook(testBook.getId(), testPatron.getId());
    }
    
    @Test
    void testCreateLoan_MissingBookId() throws Exception {
        // 蔵書IDが欠落
        mockMvc.perform(post("/loans")
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/new"))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, never()).loanBook(any(), any());
    }
    
    @Test
    void testCreateLoan_MissingPatronId() throws Exception {
        // 利用者IDが欠落
        mockMvc.perform(post("/loans")
                        .param("bookId", testBook.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/new"))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, never()).loanBook(any(), any());
    }
    
    @Test
    void testCreateLoan_BookAlreadyLoaned() throws Exception {
        // 既に貸出中の蔵書
        when(loanService.loanBook(testBook.getId(), testPatron.getId()))
                .thenThrow(new IllegalArgumentException("この蔵書は既に貸出中です"));
        
        mockMvc.perform(post("/loans")
                        .param("bookId", testBook.getId().toString())
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/loans/new?bookId=*&patronId=*"))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, times(1)).loanBook(testBook.getId(), testPatron.getId());
    }
    
    @Test
    void testCreateLoan_MaxLoanLimitReached() throws Exception {
        // 最大貸出数に達している
        when(loanService.loanBook(testBook.getId(), testPatron.getId()))
                .thenThrow(new IllegalArgumentException("最大貸出数（5冊）に達しています"));
        
        mockMvc.perform(post("/loans")
                        .param("bookId", testBook.getId().toString())
                        .param("patronId", testPatron.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, times(1)).loanBook(testBook.getId(), testPatron.getId());
    }
    
    @Test
    void testReturnBook_Success() throws Exception {
        // 返却処理成功
        testLoan.setReturnDate(LocalDate.now());
        testLoan.setOverdueDays(0);
        testLoan.setStatus(LoanStatus.RETURNED);
        
        when(loanService.returnBook(testBook.getId())).thenReturn(testLoan);
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        
        mockMvc.perform(post("/loans/" + testBook.getId() + "/return"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/active"))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(loanService, times(1)).returnBook(testBook.getId());
    }
    
    @Test
    void testReturnBook_WithOverdue() throws Exception {
        // 延滞ありの返却処理
        testLoan.setReturnDate(LocalDate.now());
        testLoan.setOverdueDays(3);
        testLoan.setStatus(LoanStatus.RETURNED);
        
        when(loanService.returnBook(testBook.getId())).thenReturn(testLoan);
        when(bookService.findById(testBook.getId())).thenReturn(testBook);
        
        mockMvc.perform(post("/loans/" + testBook.getId() + "/return"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/active"))
                .andExpect(flash().attributeExists("successMessage"));
        
        verify(loanService, times(1)).returnBook(testBook.getId());
    }
    
    @Test
    void testReturnBook_NotLoaned() throws Exception {
        // 貸出中でない蔵書の返却
        when(loanService.returnBook(testBook.getId()))
                .thenThrow(new IllegalArgumentException("この蔵書は貸出中ではありません"));
        
        mockMvc.perform(post("/loans/" + testBook.getId() + "/return"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/active"))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, times(1)).returnBook(testBook.getId());
    }
    
    @Test
    void testReturnBook_InvalidId() throws Exception {
        // 無効なID
        mockMvc.perform(post("/loans/invalid-uuid/return"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/loans/active"))
                .andExpect(flash().attributeExists("errorMessage"));
        
        verify(loanService, never()).returnBook(any());
    }
}
