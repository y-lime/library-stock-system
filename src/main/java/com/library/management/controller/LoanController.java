package com.library.management.controller;

import com.library.management.model.Book;
import com.library.management.model.Loan;
import com.library.management.model.Patron;
import com.library.management.service.BookService;
import com.library.management.service.LoanService;
import com.library.management.service.PatronService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

/**
 * 貸出管理のコントローラー
 * Requirements: 3.1, 3.2, 3.5, 4.1, 4.2, 4.5, 7.1, 7.2, 8.1
 */
@Controller
@RequestMapping("/loans")
public class LoanController {
    
    private final LoanService loanService;
    private final BookService bookService;
    private final PatronService patronService;
    
    @Autowired
    public LoanController(LoanService loanService, BookService bookService, PatronService patronService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.patronService = patronService;
    }
    
    /**
     * GET /loans - 貸出履歴画面
     * Requirements: 7.1, 7.2
     * 
     * @param bookId 蔵書ID（オプション）
     * @param patronId 利用者ID（オプション）
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping
    public String loanHistory(
            @RequestParam(required = false) String bookId,
            @RequestParam(required = false) String patronId,
            Model model) {
        
        try {
            List<Loan> loans;
            
            // 蔵書IDまたは利用者IDで絞り込み
            if (bookId != null && !bookId.trim().isEmpty()) {
                UUID bookUuid = UUID.fromString(bookId.trim());
                loans = loanService.getLoanHistoryByBook(bookUuid);
                
                // 蔵書情報も取得
                Book book = bookService.findById(bookUuid);
                model.addAttribute("book", book);
                model.addAttribute("filterType", "book");
                
            } else if (patronId != null && !patronId.trim().isEmpty()) {
                UUID patronUuid = UUID.fromString(patronId.trim());
                loans = loanService.getLoanHistoryByPatron(patronUuid);
                
                // 利用者情報も取得
                Patron patron = patronService.findById(patronUuid);
                model.addAttribute("patron", patron);
                model.addAttribute("filterType", "patron");
                
            } else {
                // 全体の貸出履歴
                loans = loanService.getLoanHistory();
            }
            
            model.addAttribute("loans", loans);
            return "loans/history";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効なIDです: " + e.getMessage());
            model.addAttribute("loans", List.of());
            return "loans/history";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "貸出履歴の取得中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("loans", List.of());
            return "loans/history";
        }
    }
    
    /**
     * GET /loans/active - 貸出中一覧画面
     * Requirements: 8.1
     * 
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/active")
    public String activeLoans(Model model) {
        try {
            List<Loan> activeLoans = loanService.getActiveLoans();
            model.addAttribute("loans", activeLoans);
            return "loans/active";
            
        } catch (Exception e) {
            model.addAttribute("errorMessage", "貸出中一覧の取得中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("loans", List.of());
            return "loans/active";
        }
    }
    
    /**
     * GET /loans/new - 貸出処理画面
     * Requirements: 3.1
     * 
     * @param bookId 蔵書ID（オプション）
     * @param patronId 利用者ID（オプション）
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/new")
    public String newLoanForm(
            @RequestParam(required = false) String bookId,
            @RequestParam(required = false) String patronId,
            Model model) {
        
        try {
            // 蔵書IDが指定されている場合、蔵書情報を取得
            if (bookId != null && !bookId.trim().isEmpty()) {
                UUID bookUuid = UUID.fromString(bookId.trim());
                Book book = bookService.findById(bookUuid);
                if (book != null) {
                    model.addAttribute("selectedBook", book);
                }
            }
            
            // 利用者IDが指定されている場合、利用者情報を取得
            if (patronId != null && !patronId.trim().isEmpty()) {
                UUID patronUuid = UUID.fromString(patronId.trim());
                Patron patron = patronService.findById(patronUuid);
                if (patron != null) {
                    model.addAttribute("selectedPatron", patron);
                }
            }
            
            // 利用可能な蔵書と有効な利用者のリストを取得
            List<Book> availableBooks = bookService.findAll();
            List<Patron> activePatrons = patronService.findAll();
            
            model.addAttribute("books", availableBooks);
            model.addAttribute("patrons", activePatrons);
            
            return "loans/form";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効なIDです: " + e.getMessage());
            return "loans/form";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "貸出画面の表示中にエラーが発生しました: " + e.getMessage());
            return "loans/form";
        }
    }
    
    /**
     * POST /loans - 貸出処理
     * Requirements: 3.1, 3.2, 3.5
     * 
     * @param bookId 蔵書ID
     * @param patronId 利用者ID
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping
    public String createLoan(
            @RequestParam(required = false) String bookId,
            @RequestParam(required = false) String patronId,
            RedirectAttributes redirectAttributes) {
        
        try {
            // IDのバリデーション
            if (bookId == null || bookId.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "蔵書IDは必須です");
                return "redirect:/loans/new";
            }
            
            if (patronId == null || patronId.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "利用者IDは必須です");
                return "redirect:/loans/new";
            }
            
            UUID bookUuid = UUID.fromString(bookId.trim());
            UUID patronUuid = UUID.fromString(patronId.trim());
            
            // 貸出処理
            Loan loan = loanService.loanBook(bookUuid, patronUuid);
            
            // 成功メッセージ
            Book book = bookService.findById(bookUuid);
            Patron patron = patronService.findById(patronUuid);
            
            String message = String.format("貸出処理が完了しました。蔵書: %s、利用者: %s、返却予定日: %s",
                book != null ? book.getTitle() : "不明",
                patron != null ? patron.getName() : "不明",
                loan.getDueDate());
            
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/loans/active";
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/loans/new?bookId=" + bookId + "&patronId=" + patronId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "貸出処理中にエラーが発生しました: " + e.getMessage());
            return "redirect:/loans/new";
        }
    }
    
    /**
     * POST /loans/{id}/return - 返却処理
     * Requirements: 4.1, 4.2, 4.5
     * 
     * @param id 貸出ID（実際には蔵書IDとして使用）
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping("/{id}/return")
    public String returnBook(
            @PathVariable String id,
            RedirectAttributes redirectAttributes) {
        
        try {
            // IDを蔵書IDとして解釈
            UUID bookId = UUID.fromString(id);
            
            // 返却処理
            Loan loan = loanService.returnBook(bookId);
            
            // 成功メッセージ
            Book book = bookService.findById(bookId);
            String message = String.format("返却処理が完了しました。蔵書: %s、返却日: %s",
                book != null ? book.getTitle() : "不明",
                loan.getReturnDate());
            
            // 延滞がある場合は警告
            if (loan.getOverdueDays() != null && loan.getOverdueDays() > 0) {
                message += String.format("（延滞日数: %d日）", loan.getOverdueDays());
            }
            
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/loans/active";
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/loans/active";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "返却処理中にエラーが発生しました: " + e.getMessage());
            return "redirect:/loans/active";
        }
    }
}
