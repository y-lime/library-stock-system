package com.library.management.controller;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 蔵書管理のコントローラー
 * Requirements: 1.1, 1.2, 2.1, 2.2, 2.3, 2.4, 5.1, 5.2, 6.1, 6.2
 */
@Controller
@RequestMapping("/books")
public class BookController {
    
    private final BookService bookService;
    
    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    
    /**
     * GET /books - 蔵書一覧・検索画面
     * Requirements: 2.1, 2.2, 2.3, 2.4
     * 
     * @param searchType 検索タイプ（title, author, isbn）
     * @param searchQuery 検索クエリ
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping
    public String listBooks(
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String searchQuery,
            Model model) {
        
        try {
            List<Book> books;
            
            // 検索処理
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                String query = searchQuery.trim();
                
                switch (searchType != null ? searchType : "") {
                    case "title":
                        books = bookService.findByTitle(query);
                        model.addAttribute("searchType", "title");
                        break;
                    case "author":
                        books = bookService.findByAuthor(query);
                        model.addAttribute("searchType", "author");
                        break;
                    case "isbn":
                        books = bookService.findByIsbn(query);
                        model.addAttribute("searchType", "isbn");
                        // ISBN検索の場合、在庫集計も取得
                        if (!books.isEmpty()) {
                            Map<String, Object> summary = bookService.getInventorySummary(query);
                            model.addAttribute("inventorySummary", summary);
                        }
                        break;
                    default:
                        // デフォルトはタイトル検索
                        books = bookService.findByTitle(query);
                        model.addAttribute("searchType", "title");
                        break;
                }
                
                model.addAttribute("searchQuery", query);
            } else {
                // 検索クエリがない場合は全件取得
                books = bookService.findAll();
            }
            
            model.addAttribute("books", books);
            return "books/list";
            
        } catch (Exception e) {
            model.addAttribute("errorMessage", "蔵書の検索中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("books", List.of());
            return "books/list";
        }
    }
    
    /**
     * GET /books/new - 蔵書登録画面
     * Requirements: 1.1
     * 
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/new")
    public String newBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("isEdit", false);
        return "books/form";
    }
    
    /**
     * POST /books - 蔵書登録処理
     * Requirements: 1.1, 1.2
     * 
     * @param book 登録する蔵書
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping
    public String createBook(
            @Valid @ModelAttribute Book book,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        // バリデーションエラーチェック
        if (bindingResult.hasErrors()) {
            return "books/form";
        }
        
        try {
            Book registeredBook = bookService.registerBook(book);
            redirectAttributes.addFlashAttribute("successMessage", 
                "蔵書を登録しました: " + registeredBook.getTitle());
            return "redirect:/books/" + registeredBook.getId();
            
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.book", e.getMessage());
            return "books/form";
        } catch (Exception e) {
            bindingResult.reject("error.book", "蔵書の登録中にエラーが発生しました: " + e.getMessage());
            return "books/form";
        }
    }
    
    /**
     * GET /books/{id} - 蔵書詳細画面
     * Requirements: 2.4
     * 
     * @param id 蔵書ID
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/{id}")
    public String showBook(@PathVariable String id, Model model) {
        try {
            UUID bookId = UUID.fromString(id);
            Book book = bookService.findById(bookId);
            
            if (book == null) {
                model.addAttribute("errorMessage", "指定された蔵書が見つかりません");
                return "error/404";
            }
            
            model.addAttribute("book", book);
            
            // ISBN検索の在庫集計も表示
            if (book.getIsbn() != null && !book.getIsbn().trim().isEmpty()) {
                Map<String, Object> summary = bookService.getInventorySummary(book.getIsbn());
                model.addAttribute("inventorySummary", summary);
            }
            
            return "books/detail";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効な蔵書IDです");
            return "error/404";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "蔵書の取得中にエラーが発生しました: " + e.getMessage());
            return "error/500";
        }
    }
    
    /**
     * GET /books/{id}/edit - 蔵書編集画面
     * Requirements: 5.1
     * 
     * @param id 蔵書ID
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/{id}/edit")
    public String editBookForm(@PathVariable String id, Model model) {
        try {
            UUID bookId = UUID.fromString(id);
            Book book = bookService.findById(bookId);
            
            if (book == null) {
                model.addAttribute("errorMessage", "指定された蔵書が見つかりません");
                return "error/404";
            }
            
            // 除籍済みの蔵書は編集不可
            if (book.getStatus() == BookStatus.DECOMMISSIONED) {
                model.addAttribute("errorMessage", "除籍済みの蔵書は編集できません");
                return "error/400";
            }
            
            model.addAttribute("book", book);
            model.addAttribute("isEdit", true);
            return "books/form";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効な蔵書IDです");
            return "error/404";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "蔵書の取得中にエラーが発生しました: " + e.getMessage());
            return "error/500";
        }
    }
    
    /**
     * POST /books/{id} - 蔵書更新処理
     * Requirements: 5.1, 5.2
     * 
     * @param id 蔵書ID
     * @param book 更新する蔵書
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping("/{id}")
    public String updateBook(
            @PathVariable String id,
            @Valid @ModelAttribute Book book,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        // バリデーションエラーチェック
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "books/form";
        }
        
        try {
            UUID bookId = UUID.fromString(id);
            book.setId(bookId);
            
            Book updatedBook = bookService.updateBook(book);
            redirectAttributes.addFlashAttribute("successMessage", 
                "蔵書を更新しました: " + updatedBook.getTitle());
            return "redirect:/books/" + updatedBook.getId();
            
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.book", e.getMessage());
            model.addAttribute("isEdit", true);
            return "books/form";
        } catch (Exception e) {
            bindingResult.reject("error.book", "蔵書の更新中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("isEdit", true);
            return "books/form";
        }
    }
    
    /**
     * POST /books/{id}/decommission - 蔵書除籍処理
     * Requirements: 6.1, 6.2
     * 
     * @param id 蔵書ID
     * @param reason 除籍理由
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping("/{id}/decommission")
    public String decommissionBook(
            @PathVariable String id,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes) {
        
        try {
            UUID bookId = UUID.fromString(id);
            bookService.decommissionBook(bookId, reason);
            
            redirectAttributes.addFlashAttribute("successMessage", "蔵書を除籍しました");
            return "redirect:/books";
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/books/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "蔵書の除籍中にエラーが発生しました: " + e.getMessage());
            return "redirect:/books/" + id;
        }
    }
}
