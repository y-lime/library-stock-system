package com.library.management.service;

import com.library.management.mapper.BookMapper;
import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 蔵書管理のビジネスロジックを担当するサービス
 */
@Service
@Transactional
public class BookService {
    
    private final BookMapper bookMapper;
    private final Validator validator;
    
    @Autowired
    public BookService(BookMapper bookMapper, Validator validator) {
        this.bookMapper = bookMapper;
        this.validator = validator;
    }
    
    /**
     * 蔵書を登録する
     * Requirements: 1.1, 1.2, 1.3
     * 
     * @param book 登録する蔵書
     * @return 登録された蔵書
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    public Book registerBook(Book book) {
        // バリデーション (Requirements 1.2)
        validateBook(book);
        
        // 一意のIDを割り当て (Requirements 1.1)
        book.setId(UUID.randomUUID());
        
        // 登録日時を自動記録 (Requirements 1.4)
        LocalDateTime now = LocalDateTime.now();
        book.setCreatedAt(now);
        book.setUpdatedAt(now);
        
        // 初期状態を「利用可能」に設定 (Requirements 1.5)
        book.setStatus(BookStatus.AVAILABLE);
        
        // データベースに挿入
        bookMapper.insert(book);
        
        return book;
    }
    
    /**
     * IDで蔵書を検索する
     * Requirements: 2.4
     * 
     * @param id 蔵書ID
     * @return 蔵書、見つからない場合はnull
     */
    public Book findById(UUID id) {
        if (id == null) {
            return null;
        }
        return bookMapper.selectById(id);
    }
    
    /**
     * ISBNで蔵書を検索する
     * Requirements: 2.3
     * 
     * @param isbn ISBN
     * @return 該当する蔵書リスト
     */
    public List<Book> findByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return bookMapper.selectByIsbn(isbn.trim());
    }
    
    /**
     * タイトルで蔵書を検索する（部分一致）
     * Requirements: 2.1, 2.5
     * 
     * @param title タイトル（部分一致）
     * @return 該当する蔵書リスト（タイトル昇順）
     */
    public List<Book> findByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return bookMapper.selectByTitleLike(title.trim());
    }
    
    /**
     * 著者で蔵書を検索する
     * Requirements: 2.2, 2.5
     * 
     * @param author 著者
     * @return 該当する蔵書リスト（タイトル昇順）
     */
    public List<Book> findByAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return bookMapper.selectByAuthorLike(author.trim());
    }
    
    /**
     * 全ての蔵書を取得する（除籍を除く）
     * Requirements: 6.4
     * 
     * @return 蔵書リスト（除籍を除く、タイトル昇順）
     */
    public List<Book> findAll() {
        return bookMapper.selectByStatusNot(BookStatus.DECOMMISSIONED);
    }
    
    /**
     * 蔵書情報を更新する
     * Requirements: 5.1, 5.2, 5.3, 5.4
     * 
     * @param book 更新する蔵書
     * @return 更新された蔵書
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    public Book updateBook(Book book) {
        if (book == null || book.getId() == null) {
            throw new IllegalArgumentException("蔵書IDは必須です");
        }
        
        // 既存の蔵書を取得
        Book existingBook = bookMapper.selectById(book.getId());
        if (existingBook == null) {
            throw new IllegalArgumentException("指定された蔵書が見つかりません");
        }
        
        // バリデーション (Requirements 5.2)
        validateBook(book);
        
        // 更新日時を記録 (Requirements 5.1, 5.4)
        book.setUpdatedAt(LocalDateTime.now());
        
        // 作成日時は変更しない
        book.setCreatedAt(existingBook.getCreatedAt());
        
        // 貸出中の場合は状態を維持、そうでなければ既存の状態を維持 (Requirements 5.3)
        if (existingBook.getStatus() == BookStatus.LOANED) {
            book.setStatus(BookStatus.LOANED);
        } else {
            book.setStatus(existingBook.getStatus());
        }
        
        // 除籍情報は変更しない
        book.setDecommissionedAt(existingBook.getDecommissionedAt());
        book.setDecommissionReason(existingBook.getDecommissionReason());
        
        bookMapper.update(book);
        return book;
    }
    
    /**
     * 蔵書を除籍する
     * Requirements: 6.1, 6.2, 6.3
     * 
     * @param id 除籍する蔵書のID
     * @param reason 除籍理由
     * @throws IllegalArgumentException 貸出中の蔵書を除籍しようとした場合
     */
    public void decommissionBook(UUID id, String reason) {
        if (id == null) {
            throw new IllegalArgumentException("蔵書IDは必須です");
        }
        
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new IllegalArgumentException("指定された蔵書が見つかりません");
        }
        
        // 貸出中の蔵書は除籍できない (Requirements 6.2)
        if (book.getStatus() == BookStatus.LOANED) {
            throw new IllegalArgumentException("貸出中の蔵書は除籍できません");
        }
        
        // 除籍処理 (Requirements 6.1, 6.3)
        book.setStatus(BookStatus.DECOMMISSIONED);
        book.setDecommissionedAt(LocalDateTime.now());
        book.setDecommissionReason(reason != null ? reason : "");
        book.setUpdatedAt(LocalDateTime.now());
        
        bookMapper.update(book);
    }
    
    /**
     * ISBNごとの在庫集計を取得する
     * Requirements: 2.6, 2.7
     * 
     * @param isbn ISBN
     * @return 在庫集計情報
     */
    public Map<String, Object> getInventorySummary(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return createEmptyInventorySummary();
        }
        
        Map<String, Object> summary = bookMapper.selectInventorySummaryByIsbn(isbn.trim());
        if (summary == null) {
            return createEmptyInventorySummary();
        }
        
        return summary;
    }
    
    /**
     * 蔵書のバリデーションを行う
     * 
     * @param book バリデーション対象の蔵書
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    private void validateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("蔵書情報は必須です");
        }
        
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<Book> violation : violations) {
                sb.append(violation.getMessage()).append("; ");
            }
            throw new IllegalArgumentException(sb.toString());
        }
        
        // 追加のバリデーション
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new IllegalArgumentException("著者は必須です");
        }
    }
    
    /**
     * 空の在庫集計情報を作成する
     * 
     * @return 空の在庫集計情報
     */
    private Map<String, Object> createEmptyInventorySummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("total_count", 0L);
        summary.put("available_count", 0L);
        summary.put("loaned_count", 0L);
        summary.put("decommissioned_count", 0L);
        return summary;
    }
}